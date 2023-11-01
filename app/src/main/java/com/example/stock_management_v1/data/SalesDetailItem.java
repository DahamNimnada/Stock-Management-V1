package com.example.stock_management_v1.data;

import androidx.annotation.NonNull;

import java.math.BigDecimal;

public class SalesDetailItem {
    private final String productName;
    private final BigDecimal totalCost;
    private final BigDecimal totalSales;
    private final BigDecimal profit;

    public SalesDetailItem(String productName, BigDecimal totalCost, BigDecimal totalSales, BigDecimal profit) {
        this.productName = productName;
        this.totalCost = totalCost;
        this.totalSales = totalSales;
        this.profit = profit;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    @NonNull
    @Override
    public String toString() {
        return "SalesDetailItem{" +
                "productName='" + productName + '\'' +
                ", totalCost=" + totalCost +
                ", totalSales=" + totalSales +
                ", profit=" + profit +
                '}';
    }
}
