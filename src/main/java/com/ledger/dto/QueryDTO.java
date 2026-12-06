package com.ledger.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class QueryDTO {
    private Integer current = 1;
    private Integer size = 10;
    private LocalDate start;
    private LocalDate end;
    private Long accountId;
    private Long categoryId;
    private Long tagId;
    private String type;
    private String keyword;
    private String month;
}
