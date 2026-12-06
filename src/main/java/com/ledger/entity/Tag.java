package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("acc_tag")
public class Tag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
}
