package com.ledger.dto;

import com.ledger.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountDTO {
    @NotBlank private String name;
    @NotNull private AccountType type;
    private BigDecimal balance;
    private Boolean enabled;
    private String remark;
}
