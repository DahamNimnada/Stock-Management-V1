package com.example.stock_management_v1.dao.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.stock_management_v1.dao.AppDatabase;
import com.example.stock_management_v1.dao.interfaces.StockItemDao;
import com.example.stock_management_v1.data.StockItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class StockItemRepo {
    private final StockItemDao dao;
    private final LiveData<List<StockItem>> stockItemList;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    enum daoOperations {INSERT, UPDATE, DELETE}

    public StockItemRepo (Application application){
        AppDatabase database = AppDatabase.getInstance(application);
        dao = database.stockItemDao();
        stockItemList = dao.getAllStockItems();
    }

    public void insert (StockItem stockItem){
        asyncStockItemDaoOperations(dao, stockItem, daoOperations.INSERT.name());
    }

    public void update (StockItem stockItem){
        asyncStockItemDaoOperations(dao, stockItem, daoOperations.UPDATE.name());
    }

    public void deleteStockItem (StockItem stockItem){
        asyncStockItemDaoOperations(dao, stockItem, daoOperations.DELETE.name());
    }

    public LiveData<List<StockItem>> getStockItemsBasedOnName (String stockName) {
        return dao.getAllStockItemsBasedOnName(stockName);
    }

    public LiveData<List<StockItem>> getStockItemsBasedOnId (int id) {
        return dao.getAllStockItemsBasedOnId(id);
    }

    public LiveData<List<StockItem>> getStockItemList() {
        return stockItemList;
    }

    private void asyncStockItemDaoOperations (StockItemDao dao,
                                              StockItem stockItem, String operationName){
        executorService.execute(() -> {
            switch (operationName) {
                case "INSERT":
                    dao.insertStockItem(stockItem);
                    break;
                case "UPDATE":
                    dao.updateStockItem(stockItem);
                    break;
                case "DELETE":
                    dao.deleteStockItem(stockItem);
                default:
                    break;
            }
        });
    }
}
