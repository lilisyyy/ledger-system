package com.ledger.vo;
import com.ledger.entity.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class VoucherVO {
    private Long id;
    private LocalDate voucherDate;
    private String remark;
    private String attachment;
    private LocalDateTime createdAt;
    private List<EntryVO> entries;
    private List<Long> tagIds;
    private List<String> tagNames;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    public static VoucherVO from(Voucher v) {
        VoucherVO vo = new VoucherVO();
        vo.setId(v.getId()); vo.setVoucherDate(v.getVoucherDate()); vo.setRemark(v.getRemark());
        vo.setAttachment(v.getAttachment()); vo.setCreatedAt(v.getCreatedAt());
        return vo;
    }
    @Data
    public static class EntryVO {
        private Long id;
        private Long accountId;
        private String accountName;
        private Direction direction;
        private BigDecimal amount;
        private String summary;
        public static EntryVO from(VoucherEntry e) {
            EntryVO v = new EntryVO();
            v.setId(e.getId()); v.setAccountId(e.getAccountId()); v.setAccountName(e.getAccountName());
            v.setDirection(e.getDirection()); v.setAmount(e.getAmount()); v.setSummary(e.getSummary());
            return v;
        }
    }
}
