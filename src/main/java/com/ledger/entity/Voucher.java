package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("acc_voucher")
public class Voucher {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate voucherDate;
    private String remark;
    private String attachment;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
