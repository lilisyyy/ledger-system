package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.common.BusinessException;
import com.ledger.common.PageResult;
import com.ledger.dto.AdminQueryDTO;
import com.ledger.dto.AuthDTO;
import com.ledger.entity.*;
import com.ledger.mapper.*;
import com.ledger.service.AdminService;
import com.ledger.util.JwtUtil;
import com.ledger.util.UserContext;
import com.ledger.vo.AdminUserVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserMapper userMapper;
    private final AccountMapper accountMapper;
    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper entryMapper;
    private final VoucherTagMapper voucherTagMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final BudgetMapper budgetMapper;
    private final AdminLogMapper adminLogMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    /** 每个管理接口都重新查库校验角色，避免令牌被普通用户冒用 */
    private User requireAdmin() {
        Long id = UserContext.required();
        User admin = userMapper.selectById(id);
        if (admin == null || !admin.isAdmin()) throw new BusinessException(403, "无管理员权限");
        if (admin.getEnabled() != null && admin.getEnabled() == 0) throw new BusinessException(403, "管理员账号已被停用");
        return admin;
    }

    @Override
    public Map<String, Object> login(AuthDTO.Login dto) {
        User admin = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername()));
        if (admin == null || !encoder.matches(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!admin.isAdmin()) throw new BusinessException(403, "该账号不是管理员，请使用用户端登录");
        if (admin.getEnabled() != null && admin.getEnabled() == 0) throw new BusinessException(403, "账号已被停用");

        Map<String, Object> map = new HashMap<>();
        map.put("token", jwtUtil.generate(admin.getId(), admin.getUsername()));
        Map<String, Object> info = new HashMap<>();
        info.put("id", admin.getId());
        info.put("username", admin.getUsername());
        info.put("nickname", admin.getNickname());
        info.put("role", admin.getRole());
        map.put("userInfo", info);
        log(admin, "管理员登录", admin.getUsername(), "登录成功");
        return map;
    }

    @Override
    public Map<String, Object> overview() {
        requireAdmin();
        Map<String, Object> m = new HashMap<>();
        m.put("userCount", userMapper.selectCount(null));
        m.put("activeUserCount", userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getRole, "USER").eq(User::getEnabled, 1)));
        m.put("adminCount", userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getRole, "ADMIN")));
        m.put("accountCount", accountMapper.selectCount(null));
        m.put("voucherCount", voucherMapper.selectCount(null));
        m.put("entryCount", entryMapper.selectCount(null));
        m.put("categoryCount", categoryMapper.selectCount(null));
        m.put("tagCount", tagMapper.selectCount(null));
        m.put("budgetCount", budgetMapper.selectCount(null));

        List<Account> accounts = accountMapper.selectList(null);
        Map<Long, Account> accountMap = accounts.stream()
                .collect(Collectors.toMap(Account::getId, a -> a, (a, b) -> a));
        List<VoucherEntry> entries = entryMapper.selectList(null);

        BigDecimal income = ZERO, expense = ZERO;
        for (VoucherEntry e : entries) {
            Account a = accountMap.get(e.getAccountId());
            if (a == null) continue;
            if (a.getType() == AccountType.INCOME) income = income.add(e.getAmount());
            if (a.getType() == AccountType.EXPENSE) expense = expense.add(e.getAmount());
        }
        m.put("income", income);
        m.put("expense", expense);
        m.put("balance", income.subtract(expense));

        // 按月收支趋势（跨全部用户）
        Map<Long, List<VoucherEntry>> byVoucher = entries.stream()
                .collect(Collectors.groupingBy(VoucherEntry::getVoucherId));
        Map<String, BigDecimal[]> sums = new TreeMap<>();
        List<Voucher> vouchers = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .orderByAsc(Voucher::getVoucherDate));
        for (Voucher v : vouchers) {
            String month = v.getVoucherDate() == null ? "" : v.getVoucherDate().toString().substring(0, 7);
            BigDecimal[] arr = sums.computeIfAbsent(month, k -> new BigDecimal[]{ZERO, ZERO});
            for (VoucherEntry e : byVoucher.getOrDefault(v.getId(), Collections.emptyList())) {
                Account a = accountMap.get(e.getAccountId());
                if (a == null) continue;
                if (a.getType() == AccountType.INCOME) arr[0] = arr[0].add(e.getAmount());
                if (a.getType() == AccountType.EXPENSE) arr[1] = arr[1].add(e.getAmount());
            }
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        sums.forEach((month, arr) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("month", month); item.put("income", arr[0]); item.put("expense", arr[1]);
            trend.add(item);
        });
        m.put("trend", trend);

        List<User> latest = userMapper.selectList(Wrappers.<User>lambdaQuery()
                .orderByDesc(User::getCreatedAt).last("limit 5"));
        m.put("latestUsers", latest.stream().map(this::toUserVO).collect(Collectors.toList()));
        return m;
    }

    @Override
    public PageResult<AdminUserVO> users(AdminQueryDTO q) {
        requireAdmin();
        boolean kw = q.getKeyword() != null && !q.getKeyword().isBlank();
        IPage<User> page = userMapper.selectPage(new Page<>(q.getCurrent(), q.getSize()),
                Wrappers.<User>lambdaQuery()
                        .and(kw, w -> w.like(User::getUsername, q.getKeyword())
                                .or().like(User::getNickname, q.getKeyword()))
                        .eq(q.getRole() != null && !q.getRole().isBlank(), User::getRole, q.getRole())
                        .eq(q.getEnabled() != null, User::getEnabled, q.getEnabled())
                        .orderByDesc(User::getCreatedAt));
        return PageResult.of(page, this::toUserVO);
    }

    private AdminUserVO toUserVO(User u) {
        AdminUserVO v = new AdminUserVO();
        v.setId(u.getId()); v.setUsername(u.getUsername()); v.setNickname(u.getNickname());
        v.setEmail(u.getEmail()); v.setRole(u.getRole()); v.setEnabled(u.getEnabled());
        v.setCreatedAt(u.getCreatedAt());
        v.setAccountCount(accountMapper.selectCount(Wrappers.<Account>lambdaQuery().eq(Account::getUserId, u.getId())));
        v.setVoucherCount(voucherMapper.selectCount(Wrappers.<Voucher>lambdaQuery().eq(Voucher::getUserId, u.getId())));
        BigDecimal expense = ZERO;
        List<Account> accounts = accountMapper.selectList(Wrappers.<Account>lambdaQuery().eq(Account::getUserId, u.getId()));
        for (Account a : accounts) {
            if (a.getType() == AccountType.EXPENSE) expense = expense.add(a.getBalance() == null ? ZERO : a.getBalance());
        }
        v.setExpenseTotal(expense);
        return v;
    }

    @Override
    public Map<String, Object> userDetail(Long id) {
        requireAdmin();
        User target = userMapper.selectById(id);
        if (target == null) throw new BusinessException("用户不存在");
        Map<String, Object> m = new HashMap<>();
        m.put("user", toUserVO(target));

        BigDecimal asset = ZERO, liability = ZERO, equity = ZERO, income = ZERO, expense = ZERO;
        for (Account a : accountMapper.selectList(Wrappers.<Account>lambdaQuery().eq(Account::getUserId, id))) {
            BigDecimal b = a.getBalance() == null ? ZERO : a.getBalance();
            if (a.getType() == AccountType.ASSET) asset = asset.add(b);
            if (a.getType() == AccountType.LIABILITY) liability = liability.add(b);
            if (a.getType() == AccountType.EQUITY) equity = equity.add(b);
            if (a.getType() == AccountType.INCOME) income = income.add(b);
            if (a.getType() == AccountType.EXPENSE) expense = expense.add(b);
        }
        m.put("asset", asset); m.put("liability", liability); m.put("equity", equity);
        m.put("income", income); m.put("expense", expense);

        List<Voucher> recent = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, id).orderByDesc(Voucher::getVoucherDate).last("limit 5"));
        List<Map<String, Object>> items = new ArrayList<>();
        for (Voucher v : recent) {
            List<VoucherEntry> es = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery().eq(VoucherEntry::getVoucherId, v.getId()));
            BigDecimal total = es.stream().filter(e -> "DEBIT".equals(e.getDirection()))
                    .map(VoucherEntry::getAmount).reduce(ZERO, BigDecimal::add);
            Map<String, Object> item = new HashMap<>();
            item.put("date", v.getVoucherDate()); item.put("remark", v.getRemark());
            item.put("amount", total); item.put("entryCount", es.size());
            items.add(item);
        }
        m.put("recentVouchers", items);
        return m;
    }

    @Override
    public void setEnabled(Long id, Integer enabled) {
        User admin = requireAdmin();
        if (admin.getId().equals(id)) throw new BusinessException("不能操作系统管理员自身的账号状态");
        User target = userMapper.selectById(id);
        if (target == null) throw new BusinessException("用户不存在");
        if (target.isAdmin()) throw new BusinessException("不能停用其他管理员账号");
        target.setEnabled(enabled == null ? 1 : enabled);
        userMapper.updateById(target);
        log(admin, enabled != null && enabled == 0 ? "停用用户" : "启用用户", target.getUsername(), null);
    }

    @Override
    public void resetPassword(Long id, String password) {
        User admin = requireAdmin();
        if (admin.getId().equals(id)) throw new BusinessException("请到个人中心修改管理员密码");
        User target = userMapper.selectById(id);
        if (target == null) throw new BusinessException("用户不存在");
        if (target.isAdmin()) throw new BusinessException("不能重置其他管理员账号密码");
        if (password == null || password.length() < 6) throw new BusinessException("新密码长度不能少于 6 位");
        target.setPassword(encoder.encode(password));
        userMapper.updateById(target);
        log(admin, "重置密码", target.getUsername(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUser(Long id) {
        User admin = requireAdmin();
        if (admin.getId().equals(id)) throw new BusinessException("不能删除系统管理员自身");
        User target = userMapper.selectById(id);
        if (target == null) throw new BusinessException("用户不存在");
        if (target.isAdmin()) throw new BusinessException("不能删除管理员账号");

        voucherTagMapper.delete(Wrappers.<VoucherTag>lambdaQuery().eq(VoucherTag::getUserId, id));
        entryMapper.delete(Wrappers.<VoucherEntry>lambdaQuery().eq(VoucherEntry::getUserId, id));
        voucherMapper.delete(Wrappers.<Voucher>lambdaQuery().eq(Voucher::getUserId, id));
        budgetMapper.delete(Wrappers.<Budget>lambdaQuery().eq(Budget::getUserId, id));
        tagMapper.delete(Wrappers.<Tag>lambdaQuery().eq(Tag::getUserId, id));
        categoryMapper.delete(Wrappers.<Category>lambdaQuery().eq(Category::getUserId, id));
        accountMapper.delete(Wrappers.<Account>lambdaQuery().eq(Account::getUserId, id));
        userMapper.deleteById(id);
        log(admin, "删除用户", target.getUsername(), "同时清理该用户全部账务数据");
    }

    @Override
    public PageResult<Map<String, Object>> vouchers(AdminQueryDTO q) {
        requireAdmin();
        boolean kw = q.getKeyword() != null && !q.getKeyword().isBlank();
        IPage<Voucher> page = voucherMapper.selectPage(new Page<>(q.getCurrent(), q.getSize()),
                Wrappers.<Voucher>lambdaQuery()
                        .eq(q.getUserId() != null, Voucher::getUserId, q.getUserId())
                        .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                        .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd())
                        .like(kw, Voucher::getRemark, q.getKeyword())
                        .orderByDesc(Voucher::getVoucherDate, Voucher::getId));
        return PageResult.of(page, v -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", v.getId());
            m.put("date", v.getVoucherDate());
            m.put("remark", v.getRemark());
            User u = userMapper.selectById(v.getUserId());
            m.put("username", u == null ? "" : u.getUsername());
            List<VoucherEntry> es = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                    .eq(VoucherEntry::getVoucherId, v.getId()).orderByAsc(VoucherEntry::getDirection));
            m.put("amount", es.stream().filter(e -> "DEBIT".equals(e.getDirection()))
                    .map(VoucherEntry::getAmount).reduce(ZERO, BigDecimal::add));
            m.put("entryCount", es.size());
            m.put("entries", es.stream().map(e -> {
                Map<String, Object> em = new HashMap<>();
                em.put("accountName", e.getAccountName());
                em.put("direction", e.getDirection());
                em.put("amount", e.getAmount());
                em.put("summary", e.getSummary());
                return em;
            }).collect(Collectors.toList()));
            return m;
        });
    }

    @Override
    public PageResult<Map<String, Object>> accounts(AdminQueryDTO q) {
        requireAdmin();
        boolean kw = q.getKeyword() != null && !q.getKeyword().isBlank();
        IPage<Account> page = accountMapper.selectPage(new Page<>(q.getCurrent(), q.getSize()),
                Wrappers.<Account>lambdaQuery()
                        .eq(q.getUserId() != null, Account::getUserId, q.getUserId())
                        .like(kw, Account::getName, q.getKeyword())
                        .orderByAsc(Account::getUserId, Account::getType, Account::getId));
        return PageResult.of(page, a -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("type", a.getType());
            m.put("typeName", typeName(a.getType()));
            m.put("balance", a.getBalance());
            m.put("enabled", a.getEnabled());
            User u = userMapper.selectById(a.getUserId());
            m.put("username", u == null ? "" : u.getUsername());
            return m;
        });
    }

    @Override
    public PageResult<AdminLog> logs(AdminQueryDTO q) {
        requireAdmin();
        boolean kw = q.getKeyword() != null && !q.getKeyword().isBlank();
        IPage<AdminLog> page = adminLogMapper.selectPage(new Page<>(q.getCurrent(), q.getSize()),
                Wrappers.<AdminLog>lambdaQuery()
                        .and(kw, w -> w.like(AdminLog::getOperation, q.getKeyword())
                                .or().like(AdminLog::getTarget, q.getKeyword())
                                .or().like(AdminLog::getAdminName, q.getKeyword()))
                        .orderByDesc(AdminLog::getCreatedAt));
        return PageResult.of(page, l -> l);
    }

    private String typeName(AccountType type) {
        if (type == null) return "";
        return switch (type) {
            case ASSET -> "资产";
            case LIABILITY -> "负债";
            case EQUITY -> "权益";
            case INCOME -> "收入";
            case EXPENSE -> "支出";
        };
    }

    private void log(User admin, String operation, String target, String detail) {
        AdminLog l = new AdminLog();
        l.setAdminId(admin.getId());
        l.setAdminName(admin.getUsername());
        l.setOperation(operation);
        l.setTarget(target);
        l.setDetail(detail);
        l.setIp(currentIp());
        adminLogMapper.insert(l);
    }

    private String currentIp() {
        try {
            HttpServletRequest req = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String ip = req.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank()) ip = req.getRemoteAddr();
            return ip;
        } catch (Exception e) {
            return "";
        }
    }
}
