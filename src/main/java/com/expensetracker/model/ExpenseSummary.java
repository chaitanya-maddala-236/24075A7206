package com.expensetracker.model;

import java.math.BigDecimal;

public class ExpenseSummary {
    private long transactionCount;
    private BigDecimal totalAmount;

    public long getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(long transactionCount) {
        this.transactionCount = transactionCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
