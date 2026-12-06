package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ledger.dto.QueryDTO;
import com.ledger.entity.*;
import com.ledger.mapper.*;
import com.ledger.service.AnalysisService;
import com.ledger.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {
    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper entryMapper;
    private final AccountMapper accountMapper;
    private final CategoryMapper categoryMapper;

    private List<VoucherEntry> entriesIn(QueryDTO q) {
        Long uid = UserContext.required();
        List<Voucher> vs = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, uid)
                .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd()));
        if (vs.isEmpty()) return Collections.emptyList();
        Map<Long, LocalDate> dateMap = vs.stream().collect(Collectors.toMap(Voucher::getId, Voucher::getVoucherDate));
        return entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                .in(VoucherEntry::getVoucherId, dateMap.keySet())).stream()
                .peek(e -> {}) // date stored in Voucher; aggregation by month handled below via id map
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> overview(QueryDTO q) {
        BigDecimal income = BigDecimal.ZERO, expense = BigDecimal.ZERO;
        for (VoucherEntry e : entriesIn(q)) {
            Account a = accountMapper.selectById(e.getAccountId());
            if (a == null) continue;
            if (a.getType() == AccountType.INCOME) income = income.add(e.getAmount());
            if (a.getType() == AccountType.EXPENSE) expense = expense.add(e.getAmount());
        }
        Map<String, Object> m = new HashMap<>();
        m.put("income", income); m.put("expense", expense); m.put("balance", income.subtract(expense));
        return m;
    }

    @Override
    public Map<String, Object> expensePie(QueryDTO q) {
        Map<String, BigDecimal> sums = new LinkedHashMap<>();
        for (VoucherEntry e : entriesIn(q)) {
            Account a = accountMapper.selectById(e.getAccountId());
            if (a == null || a.getType() != AccountType.EXPENSE) continue;
            sums.merge(a.getName(), e.getAmount(), BigDecimal::add);
        }
        List<Map<String, Object>> data = sums.entrySet().stream().map(en -> {
            Map<String, Object> m = new HashMap<>(); m.put("name", en.getKey()); m.put("value", en.getValue());
            return m;
        }).collect(Collectors.toList());
        Map<String, Object> r = new HashMap<>(); r.put("data", data); return r;
    }

    @Override
    public Map<String, Object> trend(QueryDTO q) {
        Map<String, BigDecimal[]> sums = new TreeMap<>();
        Long uid = UserContext.required();
        List<Voucher> vs = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, uid)
                .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd()));
        for (Voucher v : vs) {
            String key = v.getVoucherDate() == null ? "" : v.getVoucherDate().toString().substring(0, 7);
            BigDecimal[] arr = sums.computeIfAbsent(key, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            List<VoucherEntry> es = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                    .eq(VoucherEntry::getVoucherId, v.getId()));
            for (VoucherEntry e : es) {
                Account a = accountMapper.selectById(e.getAccountId());
                if (a == null) continue;
                if (a.getType() == AccountType.INCOME) arr[0] = arr[0].add(e.getAmount());
                if (a.getType() == AccountType.EXPENSE) arr[1] = arr[1].add(e.getAmount());
            }
        }
        List<Map<String, Object>> data = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> en : sums.entrySet()) {
            Map<String, Object> m = new HashMap<>();
            m.put("month", en.getKey()); m.put("income", en.getValue()[0]); m.put("expense", en.getValue()[1]);
            data.add(m);
        }
        Map<String, Object> r = new HashMap<>(); r.put("data", data); return r;
    }

    @Override
    public Map<String, Object> categoryCompare(QueryDTO q) {
        // 按分类+月份汇总（简化版：按分类汇总）
        Map<String, Map<String, BigDecimal>> matrix = new LinkedHashMap<>();
        Long uid = UserContext.required();
        List<Voucher> vs = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, uid)
                .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd()));
        for (Voucher v : vs) {
            String month = v.getVoucherDate() == null ? "" : v.getVoucherDate().toString().substring(0, 7);
            List<VoucherEntry> es = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                    .eq(VoucherEntry::getVoucherId, v.getId()));
            for (VoucherEntry e : es) {
                Account a = accountMapper.selectById(e.getAccountId());
                if (a == null || a.getType() != AccountType.EXPENSE) continue;
                matrix.computeIfAbsent(a.getName(), k -> new TreeMap<>())
                      .merge(month, e.getAmount(), BigDecimal::add);
            }
        }
        List<Map<String, Object>> data = new ArrayList<>();
        matrix.forEach((cat, monthly) -> monthly.forEach((month, amt) -> {
            Map<String, Object> m = new HashMap<>();
            m.put("category", cat); m.put("month", month); m.put("amount", amt); data.add(m);
        }));
        Map<String, Object> r = new HashMap<>(); r.put("data", data); return r;
    }

    @Override
    public Map<String, Object> assets(QueryDTO q) {
        BigDecimal asset = BigDecimal.ZERO, liability = BigDecimal.ZERO, equity = BigDecimal.ZERO;
        for (Account a : accountMapper.selectList(Wrappers.<Account>lambdaQuery()
                .eq(Account::getUserId, UserContext.required()))) {
            BigDecimal b = a.getBalance() == null ? BigDecimal.ZERO : a.getBalance();
            if (a.getType() == AccountType.ASSET) asset = asset.add(b);
            if (a.getType() == AccountType.LIABILITY) liability = liability.add(b);
            if (a.getType() == AccountType.EQUITY) equity = equity.add(b);
        }
        Map<String, Object> m = new HashMap<>();
        m.put("asset", asset); m.put("liability", liability); m.put("equity", equity);
        return m;
    }
}
