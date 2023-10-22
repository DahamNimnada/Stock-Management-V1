package com.example.stock_management_v1.data;

import androidx.annotation.NonNull;

import java.util.List;

public class BackupDatabase {
    private List<StockItem> allStockItemData;
    private List<ProductItem> allProductItemData;
    private List<StockRecord> allStockRecordData;

    public BackupDatabase(List<StockItem> allStockItemData, List<ProductItem> allProductItemData, List<StockRecord> allStockRecordData) {
        this.allStockItemData = allStockItemData;
        this.allProductItemData = allProductItemData;
        this.allStockRecordData = allStockRecordData;
    }

    public BackupDatabase() {}

    public List<StockItem> getAllStockItemData() {
        return allStockItemData;
    }

    public List<ProductItem> getAllProductItemData() {
        return allProductItemData;
    }

    public List<StockRecord> getAllStockRecordData() {
        return allStockRecordData;
    }

    @NonNull
    @Override
    public String toString() {
        return "BackupDatabase{" +
                "allStockItemData=" + allStockItemData +
                ", allProductItemData=" + allProductItemData +
                ", allStockRecordData=" + allStockRecordData +
                '}';
    }
}
