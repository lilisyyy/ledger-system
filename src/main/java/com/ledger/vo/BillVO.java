package com.ledger.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Data
public class BillVO {
    private Long voucherId;
    private LocalDate voucherDate;
    private String remark;
    private String accountName;
    private String categoryName;
    private String type;
    private BigDecimal amount;
    private List<String> tagNames;
}
