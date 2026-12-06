package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.common.PageResult;
import com.ledger.dto.QueryDTO;
import com.ledger.dto.VoucherDTO;
import com.ledger.entity.*;
import com.ledger.mapper.VoucherMapper;
import com.ledger.service.AccountService;
import com.ledger.service.VoucherService;
import com.ledger.util.UserContext;
import com.ledger.vo.VoucherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {
    private final com.ledger.mapper.VoucherEntryMapper entryMapper;
    private final com.ledger.mapper.VoucherTagMapper voucherTagMapper;
    private final com.ledger.mapper.AccountMapper accountMapper;
    private final com.ledger.mapper.TagMapper tagMapper;
    private final AccountService accountService;

    @Override
    public PageResult<VoucherVO> page(QueryDTO q) {
        Page<Voucher> page = new Page<>(q.getCurrent(), q.getSize());
        IPage<Voucher> result = page(page, Wrappers.<Voucher>lambdaQuery()
                .eq(Voucher::getUserId, UserContext.required())
                .ge(q.getStart() != null, Voucher::getVoucherDate, q.getStart())
                .le(q.getEnd() != null, Voucher::getVoucherDate, q.getEnd())
                .like(q.getKeyword() != null && !q.getKeyword().isBlank(), Voucher::getRemark, q.getKeyword())
                .orderByDesc(Voucher::getVoucherDate, Voucher::getId));
        return PageResult.of(result, v -> detail(v.getId()));
    }

    @Override
    public VoucherVO detail(Long id) {
        Voucher v = getById(id);
        if (v == null || !v.getUserId().equals(UserContext.required())) throw new BusinessException("凭证不存在");
        VoucherVO vo = VoucherVO.from(v);
        List<VoucherEntry> entries = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                .eq(VoucherEntry::getVoucherId, id).orderByAsc(VoucherEntry::getDirection));
        vo.setEntries(entries.stream().map(VoucherVO.EntryVO::from).collect(Collectors.toList()));
        List<Long> tagIds = voucherTagMapper.selectList(Wrappers.<VoucherTag>lambdaQuery()
                .eq(VoucherTag::getVoucherId, id)).stream().map(VoucherTag::getTagId).collect(Collectors.toList());
        vo.setTagIds(tagIds);
        vo.setTagNames(tagIds.stream().map(t -> tagMapper.selectById(t)).filter(java.util.Objects::nonNull)
                .map(Tag::getName).collect(Collectors.toList()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(VoucherDTO dto) {
        validate(dto);
        Voucher v = new Voucher();
        v.setUserId(UserContext.required());
        v.setVoucherDate(dto.getVoucherDate());
        v.setRemark(dto.getRemark());
        v.setAttachment(dto.getAttachment());
        save(v);
        saveEntriesAndTags(v.getId(), dto);
        applyBalance(dto.getEntries(), false);
        return v.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, VoucherDTO dto) {
        Voucher old = getById(id);
        if (old == null || !old.getUserId().equals(UserContext.required())) throw new BusinessException("凭证不存在");
        validate(dto);
        // 回滚旧分录对余额的影响
        List<VoucherEntry> oldEntries = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                .eq(VoucherEntry::getVoucherId, id));
        applyBalance(oldEntries.stream().map(e -> {
            VoucherDTO.Entry d = new VoucherDTO.Entry();
            d.setAccountId(e.getAccountId()); d.setDirection(e.getDirection()); d.setAmount(e.getAmount());
            return d;
        }).collect(Collectors.toList()), true);
        // 删除旧分录与标签
        entryMapper.delete(Wrappers.<VoucherEntry>lambdaQuery().eq(VoucherEntry::getVoucherId, id));
        voucherTagMapper.delete(Wrappers.<VoucherTag>lambdaQuery().eq(VoucherTag::getVoucherId, id));
        // 更新凭证
        old.setVoucherDate(dto.getVoucherDate());
        old.setRemark(dto.getRemark());
        old.setAttachment(dto.getAttachment());
        updateById(old);
        saveEntriesAndTags(id, dto);
        applyBalance(dto.getEntries(), false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        Voucher v = getById(id);
        if (v == null || !v.getUserId().equals(UserContext.required())) throw new BusinessException("凭证不存在");
        List<VoucherEntry> entries = entryMapper.selectList(Wrappers.<VoucherEntry>lambdaQuery()
                .eq(VoucherEntry::getVoucherId, id));
        applyBalance(entries.stream().map(e -> {
            VoucherDTO.Entry d = new VoucherDTO.Entry();
            d.setAccountId(e.getAccountId()); d.setDirection(e.getDirection()); d.setAmount(e.getAmount());
            return d;
        }).collect(Collectors.toList()), true);
        entryMapper.delete(Wrappers.<VoucherEntry>lambdaQuery().eq(VoucherEntry::getVoucherId, id));
        voucherTagMapper.delete(Wrappers.<VoucherTag>lambdaQuery().eq(VoucherTag::getVoucherId, id));
        removeById(id);
    }

    private void validate(VoucherDTO dto) {
        BigDecimal debit = BigDecimal.ZERO, credit = BigDecimal.ZERO;
        Map<Long, Account> cache = new HashMap<>();
        for (VoucherDTO.Entry e : dto.getEntries()) {
            if (e.getAmount() == null || e.getAmount().compareTo(BigDecimal.ZERO) <= 0)
                throw new BusinessException("分录金额必须大于0");
            Account a = cache.computeIfAbsent(e.getAccountId(), accountMapper::selectById);
            if (a == null || !a.getUserId().equals(UserContext.required())) throw new BusinessException("科目不存在或无权使用");
            if (Boolean.FALSE.equals(a.getEnabled())) throw new BusinessException("科目【" + a.getName() + "】已停用");
            if (e.getDirection() == Direction.DEBIT) debit = debit.add(e.getAmount());
            else credit = credit.add(e.getAmount());
        }
        if (dto.getEntries().size() < 2) throw new BusinessException("一张凭证至少需要两条分录");
        if (debit.compareTo(credit) != 0) throw new BusinessException("借贷不平衡：借方 " + debit + "，贷方 " + credit);
    }

    private void saveEntriesAndTags(Long voucherId, VoucherDTO dto) {
        Long userId = UserContext.required();
        for (VoucherDTO.Entry e : dto.getEntries()) {
            VoucherEntry entry = new VoucherEntry();
            entry.setVoucherId(voucherId);
            entry.setUserId(userId);
            entry.setAccountId(e.getAccountId());
            Account a = accountMapper.selectById(e.getAccountId());
            entry.setAccountName(a == null ? "" : a.getName());
            entry.setDirection(e.getDirection());
            entry.setAmount(e.getAmount());
            entry.setSummary(e.getSummary());
            entryMapper.insert(entry);
        }
        if (dto.getTagIds() != null) {
            for (Long tagId : dto.getTagIds()) {
                VoucherTag vt = new VoucherTag();
                vt.setVoucherId(voucherId); vt.setTagId(tagId); vt.setUserId(userId);
                voucherTagMapper.insert(vt);
            }
        }
    }

    /** 按会计恒等式更新余额：资产/支出借增贷减；负债/权益/收入贷增借减 */
    private void applyBalance(List<VoucherDTO.Entry> entries, boolean reverse) {
        for (VoucherDTO.Entry e : entries) {
            Account a = accountMapper.selectById(e.getAccountId());
            if (a == null) continue;
            BigDecimal amount = e.getAmount();
            boolean increaseByDebit = (a.getType() == AccountType.ASSET || a.getType() == AccountType.EXPENSE);
            boolean increase = (e.getDirection() == Direction.DEBIT) == increaseByDebit;
            if (reverse) increase = !increase;
            BigDecimal delta = increase ? amount : amount.negate();
            a.setBalance((a.getBalance() == null ? BigDecimal.ZERO : a.getBalance()).add(delta));
            accountMapper.updateById(a);
        }
    }
}
