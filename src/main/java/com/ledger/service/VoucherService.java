package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.common.PageResult;
import com.ledger.dto.QueryDTO;
import com.ledger.dto.VoucherDTO;
import com.ledger.entity.Voucher;
import com.ledger.vo.VoucherVO;

public interface VoucherService extends IService<Voucher> {
    PageResult<VoucherVO> page(QueryDTO q);
    VoucherVO detail(Long id);
    Long create(VoucherDTO dto);
    void update(Long id, VoucherDTO dto);
    void remove(Long id);
}
