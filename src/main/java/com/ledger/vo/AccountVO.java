package com.ledger.vo;
import com.ledger.entity.Account;
import com.ledger.entity.AccountType;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class AccountVO {
    private Long id;
    private String name;
    private AccountType type;
    private String typeName;
    private BigDecimal balance;
    private Boolean enabled;
    private String remark;
    public static AccountVO from(Account a) {
        AccountVO v = new AccountVO();
        v.setId(a.getId()); v.setName(a.getName()); v.setType(a.getType());
        v.setTypeName(typeName(a.getType())); v.setBalance(a.getBalance());
        v.setEnabled(a.getEnabled()); v.setRemark(a.getRemark());
        return v;
    }
    public static String typeName(AccountType t) {
        if (t == null) return "";
        return switch (t) {
            case ASSET -> "资产"; case LIABILITY -> "负债"; case EQUITY -> "权益";
            case INCOME -> "收入"; case EXPENSE -> "支出";
        };
    }
}
