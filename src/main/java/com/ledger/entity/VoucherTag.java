package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("acc_voucher_tag")
public class VoucherTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long voucherId;
    private Long tagId;
    private Long userId;
}
