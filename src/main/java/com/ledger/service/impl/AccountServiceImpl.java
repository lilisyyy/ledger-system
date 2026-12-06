package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.dto.AccountDTO;
import com.ledger.entity.Account;
import com.ledger.entity.AccountType;
import com.ledger.mapper.AccountMapper;
import com.ledger.service.AccountService;
import com.ledger.util.UserContext;
import com.ledger.vo.AccountVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public List<AccountVO> listMine() {
        return list(Wrappers.<Account>lambdaQuery()
                        .eq(Account::getUserId, UserContext.required())
                        .orderByAsc(Account::getType, Account::getId))
                .stream().map(AccountVO::from).collect(Collectors.toList());
    }

    @Override
    public AccountVO detail(Long id) {
        Account a = getById(id);
        if (a == null || !a.getUserId().equals(UserContext.required())) {
            throw new BusinessException("科目不存在");
        }
        return AccountVO.from(a);
    }

    @Override
    public Long create(AccountDTO dto) {
        Account a = new Account();
        a.setUserId(UserContext.required());
        apply(a, dto);
        save(a);
        return a.getId();
    }

    @Override
    public void update(Long id, AccountDTO dto) {
        Account a = getById(id);
        if (a == null || !a.getUserId().equals(UserContext.required())) throw new BusinessException("科目不存在");
        apply(a, dto);
        updateById(a);
    }

    private void apply(Account a, AccountDTO dto) {
        a.setName(dto.getName());
        a.setType(dto.getType());
        if (dto.getBalance() != null) a.setBalance(dto.getBalance());
        else if (a.getBalance() == null) a.setBalance(BigDecimal.ZERO);
        a.setEnabled(dto.getEnabled() == null ? true : dto.getEnabled());
        a.setRemark(dto.getRemark());
    }

    @Override
    public void toggle(Long id) {
        Account a = getById(id);
        if (a == null || !a.getUserId().equals(UserContext.required())) throw new BusinessException("科目不存在");
        a.setEnabled(!Boolean.TRUE.equals(a.getEnabled()));
        updateById(a);
    }

    @Override
    public void initTemplates(Long userId) {
        List<Account> templates = Arrays.asList(
                account(userId, "现金", AccountType.ASSET),
                account(userId, "银行卡", AccountType.ASSET),
                account(userId, "微信钱包", AccountType.ASSET),
                account(userId, "支付宝", AccountType.ASSET),
                account(userId, "花呗", AccountType.LIABILITY),
                account(userId, "信用卡", AccountType.LIABILITY),
                account(userId, "净资产", AccountType.EQUITY),
                account(userId, "工资收入", AccountType.INCOME),
                account(userId, "红包收入", AccountType.INCOME),
                account(userId, "兼职收入", AccountType.INCOME),
                account(userId, "餐饮支出", AccountType.EXPENSE),
                account(userId, "交通支出", AccountType.EXPENSE),
                account(userId, "购物支出", AccountType.EXPENSE)
        );
        saveBatch(templates);
    }

    private Account account(Long userId, String name, AccountType type) {
        Account a = new Account();
        a.setUserId(userId); a.setName(name); a.setType(type);
        a.setBalance(BigDecimal.ZERO); a.setEnabled(true);
        return a;
    }
}
