package com.tripwarroom.dto;

import java.math.BigDecimal;

public class BudgetSummaryResponse {

    private BigDecimal totalBudget;
    private BigDecimal totalSpent;
    private BigDecimal remainingBudget;
    private String currency;

    public BudgetSummaryResponse(
            BigDecimal totalBudget,
            BigDecimal totalSpent,
            BigDecimal remainingBudget,
            String currency) {

        this.totalBudget = totalBudget;
        this.totalSpent = totalSpent;
        this.remainingBudget = remainingBudget;
        this.currency = currency;
    }

    public BigDecimal getTotalBudget() {
        return totalBudget;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public BigDecimal getRemainingBudget() {
        return remainingBudget;
    }

    public String getCurrency() {
        return currency;
    }
}
