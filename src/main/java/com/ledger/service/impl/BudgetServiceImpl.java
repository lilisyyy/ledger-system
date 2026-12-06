package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.entity.Account;
import com.ledger.entity.AccountType;
import com.ledger.entity.Budget;
import com.ledger.entity.Category;
import com.ledger.entity.Direction;
import com.ledger.entity.Voucher;
import com.ledger.entity.VoucherEntry;
import com.ledger.mapper.AccountMapper;
import com.ledger.mapper.BudgetMapper;
import com.ledger.mapper.CategoryMapper;
import com.ledger.mapper.VoucherEntryMapper;
import com.ledger.mapper.VoucherMapper;
import com.ledger.service.BudgetService;
import com.ledger.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl extends ServiceImpl<BudgetMapper, Budget> implements BudgetService {
    private final CategoryMapper categoryMapper;
    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper voucherEntryMapper;
    private final AccountMapper accountMapper;

    @Override
    public void saveBudget(Budget budget) {
        Long uid = UserContext.required();
        Budget exist = getOne(Wrappers.<Budget>lambdaQuery()
                .eq(Budget::getUserId, uid).eq(Budget::getCategoryId, budget.getCategoryId())
                .eq(Budget::getMonth, budget.getMonth()));
        if (exist != null) {
            exist.setAmount(budget.getAmount());
            updateById(exist);
        } else {
            budget.setId(null);
            budget.setUserId(uid);
            super.save(budget);
        }
    }

    @Override
    public List<Map<String, Object>> listWithUsage(String month) {
        Long uid = UserContext.required();
        List<Budget> budgets = list(Wrappers.<Budget>lambdaQuery()
                .eq(Budget::getUserId, uid).eq(Budget::getMonth, month));
        if (budgets.isEmpty()) return Collections.emptyList();

        // 统计该用户当月各支出科目已发生金额（与消费分析同口径：EXPENSE 科目借方金额按科目名汇总）
        Map<String, BigDecimal> usedByCategory = sumExpenseByCategory(uid, month);

        return budgets.stream().map(b -> {
            Category c = categoryMapper.selectById(b.getCategoryId());
            String categoryName = c == null ? "" : c.getName();
            BigDecimal used = usedByCategory.getOrDefault(categoryName, BigDecimal.ZERO);
            BigDecimal amount = b.getAmount() == null ? BigDecimal.ZERO : b.getAmount();

            Map<String, Object> m = new HashMap<>();
            m.put("id", b.getId());
            m.put("categoryId", b.getCategoryId());
            m.put("categoryName", categoryName);
            m.put("amount", amount);
            m.put("month", b.getMonth());
            m.put("used", used);
            BigDecimal percent = amount.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : used.multiply(new BigDecimal("100")).divide(amount, 0, BigDecimal.ROUND_HALF_UP);
            m.put("percent", percent);
            // 预警：超支 100% 以上为 over，达到 80% 为 warn，其余 normal
            String status = "normal";
            if (amount.compareTo(BigDecimal.ZERO) > 0 && used.compareTo(amount) > 0) status = "over";
            else if (amount.compareTo(BigDecimal.ZERO) > 0
                    && used.multiply(new BigDecimal("100")).divide(amount, 0, BigDecimal.ROUND_HALF_UP).intValue() >= 80)
                status = "warn";
            m.put("status", status);
            return m;
        }).collect(Collectors.toList());
    }

    /** 按科目名称汇总当月支出金额 */
    private Map<String, BigDecimal> sumExpenseByCategory(Long uid, String month) {
        YearMonth ym;
        try {
            ym = YearMonth.parse(month);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Voucher> vouchers = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, uid)
                .ge(Voucher::getVoucherDate, start)
                .le(Voucher::getVoucherDate, end));
        if (vouchers.isEmpty()) return Collections.emptyMap();

        Set<Long> voucherIds = vouchers.stream().map(Voucher::getId).collect(Collectors.toSet());
        List<VoucherEntry> entries = voucherEntryMapper.selectList(
                Wrappers.<VoucherEntry>lambdaQuery().in(VoucherEntry::getVoucherId, voucherIds));

        Map<String, BigDecimal> result = new HashMap<>();
        for (VoucherEntry e : entries) {
            if (e.getDirection() != Direction.DEBIT || e.getAmount() == null) continue;
            Account a = accountMapper.selectById(e.getAccountId());
            if (a == null || a.getType() != AccountType.EXPENSE) continue;
            String name = a.getName() == null ? "" : a.getName();
            result.merge(name, e.getAmount(), BigDecimal::add);
        }
        return result;
    }

    @Override
    public void removeBudget(Long id) {
        Budget b = getById(id);
        if (b == null || !b.getUserId().equals(UserContext.required())) throw new BusinessException("预算不存在");
        removeById(id);
    }
}
