package com.ledger.dto;

import com.ledger.entity.Direction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class VoucherDTO {
    @NotNull(message = "凭证日期不能为空")
    private LocalDate voucherDate;
    private String remark;
    private String attachment;
    private List<Long> tagIds;
    @Valid
    @NotEmpty(message = "至少需要两条分录")
    private List<Entry> entries;

    @Data
    public static class Entry {
        @NotNull(message = "科目不能为空")
        private Long accountId;
        @NotNull(message = "借贷方向不能为空")
        private Direction direction;
        @NotNull @DecimalMin(value = "0.01", message = "金额必须大于0")
        private BigDecimal amount;
        private String summary;
    }
}
