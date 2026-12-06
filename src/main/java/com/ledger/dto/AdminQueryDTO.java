package com.ledger.dto;

import lombok.Data;
import java.time.LocalDate;

/** 管理员端分页查询条件 */
@Data
public class AdminQueryDTO {
    private Integer current = 1;
    private Integer size = 10;
    private String keyword;
    private String role;
    private Integer enabled;
    private Long userId;
    private LocalDate start;
    private LocalDate end;
}
