package com.ledger.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 管理员视角的用户信息（附带账簿统计） */
@Data
public class AdminUserVO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String role;
    private Integer enabled;
    private LocalDateTime createdAt;
    private Long accountCount;
    private Long voucherCount;
    private BigDecimal expenseTotal;
}
