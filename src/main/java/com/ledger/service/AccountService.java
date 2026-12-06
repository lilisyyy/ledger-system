package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.dto.AccountDTO;
import com.ledger.entity.Account;
import com.ledger.vo.AccountVO;
import java.util.List;

public interface AccountService extends IService<Account> {
    List<AccountVO> listMine();
    AccountVO detail(Long id);
    Long create(AccountDTO dto);
    void update(Long id, AccountDTO dto);
    void toggle(Long id);
    void initTemplates(Long userId);
}
