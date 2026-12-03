package com.tripwarroom.dto;

import java.math.BigDecimal;

public class MemberBalanceResponse {

    private Long userId;
    private BigDecimal totalPaid;
    private BigDecimal totalShare;
    private BigDecimal netBalance;

    public MemberBalanceResponse(
            Long userId,
            BigDecimal totalPaid,
            BigDecimal totalShare,
            BigDecimal netBalance) {

        this.userId = userId;
        this.totalPaid = totalPaid;
        this.totalShare = totalShare;
        this.netBalance = netBalance;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public BigDecimal getTotalShare() {
        return totalShare;
    }

    public BigDecimal getNetBalance() {
        return netBalance;
    }
}
