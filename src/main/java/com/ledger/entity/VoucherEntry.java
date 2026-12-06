package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("acc_voucher_entry")
public class VoucherEntry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long voucherId;
    private Long userId;
    private Long accountId;
    private String accountName;
    private Direction direction;
    private BigDecimal amount;
    private String summary;
}
