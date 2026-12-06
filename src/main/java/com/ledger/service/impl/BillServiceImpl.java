package com.ledger.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.common.PageResult;
import com.ledger.dto.QueryDTO;
import com.ledger.entity.*;
import com.ledger.mapper.*;
import com.ledger.service.BillService;
import com.ledger.util.UserContext;
import com.ledger.vo.BillVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {
    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper entryMapper;
    private final VoucherTagMapper voucherTagMapper;
    private final TagMapper tagMapper;
    private final AccountMapper accountMapper;

    @Override
    public PageResult<BillVO> page(QueryDTO q) {
        Long uid = UserContext.required();
        List<BillVO> all = buildBills(uid, q);
        int from = Math.max(0, (q.getCurrent() - 1) * q.getSize());
        int to = Math.min(all.size(), from + q.getSize());
        PageResult<BillVO> r = new PageResult<>();
        r.setTotal(all.size()); r.setSize(q.getSize()); r.setCurrent(q.getCurrent());
        r.setRecords(from < to ? all.subList(from, to) : Collections.emptyList());
        return r;
    }

    private List<BillVO> buildBills(Long uid, QueryDTO q) {
        List<Voucher> vouchers = voucherMapper.selectList(Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, uid)
                .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd())
                .like(q.getKeyword() != null && !q.getKeyword().isBlank(), Voucher::getRemark, q.getKeyword())
                .orderByDesc(Voucher::getVoucherDate, Voucher::getId));
        if (vouchers.isEmpty()) return Collections.emptyList();
        List<Long> vids = vouchers.stream().map(Voucher::getId).collect(Collectors.toList());
        List<VoucherEntry> entries = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                .in(VoucherEntry::getVoucherId, vids));
        Map<Long, List<VoucherEntry>> byVoucher = entries.stream()
                .collect(Collectors.groupingBy(VoucherEntry::getVoucherId));
        Map<Long, String> tagNames = new HashMap<>();
        List<VoucherTag> vts = voucherTagMapper.selectList(Wrappers.<VoucherTag>lambdaQuery()
                .in(VoucherTag::getVoucherId, vids));
        Map<Long, List<Long>> tagsByVoucher = vts.stream().collect(Collectors.groupingBy(
                VoucherTag::getVoucherId, Collectors.mapping(VoucherTag::getTagId, Collectors.toList())));
        tagsByVoucher.values().stream().flatMap(List::stream).distinct().forEach(id -> {
            Tag t = tagMapper.selectById(id);
            if (t != null) tagNames.put(id, t.getName());
        });
        List<BillVO> result = new ArrayList<>();
        for (Voucher v : vouchers) {
            List<VoucherEntry> es = byVoucher.getOrDefault(v.getId(), Collections.emptyList());
            VoucherEntry fund = es.stream().filter(e -> {
                Account a = accountMapper.selectById(e.getAccountId());
                return a != null && (a.getType() == AccountType.ASSET || a.getType() == AccountType.LIABILITY);
            }).findFirst().orElse(null);
            VoucherEntry other = es.stream().filter(e -> {
                Account a = accountMapper.selectById(e.getAccountId());
                return a != null && (a.getType() == AccountType.INCOME || a.getType() == AccountType.EXPENSE);
            }).findFirst().orElse(null);
            if (fund == null && other == null) continue;
            BillVO b = new BillVO();
            b.setVoucherId(v.getId()); b.setVoucherDate(v.getVoucherDate()); b.setRemark(v.getRemark());
            b.setAccountName(fund == null ? "" : fund.getAccountName());
            b.setCategoryName(other == null ? "转账" : other.getAccountName());
            // 资金账户在贷方 => 支出，借方 => 收入
            b.setType(fund == null ? "转账" : (fund.getDirection() == Direction.CREDIT ? "支出" : "收入"));
            b.setAmount(other == null ? (fund == null ? BigDecimal.ZERO : fund.getAmount()) : other.getAmount());
            List<Long> tids = tagsByVoucher.getOrDefault(v.getId(), Collections.emptyList());
            b.setTagNames(tids.stream().map(tagNames::get).filter(Objects::nonNull).collect(Collectors.toList()));
            if (q.getType() != null && !q.getType().isBlank() && !q.getType().equals(b.getType())) continue;
            if (q.getTagId() != null && !tids.contains(q.getTagId())) continue;
            if (q.getAccountId() != null && (fund == null || !q.getAccountId().equals(fund.getAccountId()))) continue;
            result.add(b);
        }
        return result;
    }

    @Override
    public void exportExcel(QueryDTO q, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String name = URLEncoder.encode("账单流水", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + name + ".xlsx");
        List<BillExcel> rows = buildBills(UserContext.required(), q).stream().map(b -> {
            BillExcel e = new BillExcel();
            e.setDate(b.getVoucherDate() == null ? "" : b.getVoucherDate().toString());
            e.setType(b.getType()); e.setCategory(b.getCategoryName());
            e.setAccount(b.getAccountName()); e.setAmount(b.getAmount()); e.setRemark(b.getRemark());
            return e;
        }).collect(Collectors.toList());
        EasyExcel.write(response.getOutputStream(), BillExcel.class).sheet("账单流水").doWrite(rows);
    }

    @Override
    public void importExcel(MultipartFile file) {
        // 简易导入：解析 Excel 行，生成对应的简易流水凭证
        throw new UnsupportedOperationException("请使用新增凭证接口批量记账，或在此扩展 EasyExcel 解析");
    }

    @Data
    public static class BillExcel {
        @ExcelProperty("日期") private String date;
        @ExcelProperty("收支类型") private String type;
        @ExcelProperty("分类") private String category;
        @ExcelProperty("账户") private String account;
        @ExcelProperty("金额") private BigDecimal amount;
        @ExcelProperty("备注") private String remark;
    }
}
