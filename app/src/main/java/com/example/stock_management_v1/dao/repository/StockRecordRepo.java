package com.example.stock_management_v1.dao.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.stock_management_v1.dao.AppDatabase;
import com.example.stock_management_v1.dao.interfaces.StockRecordDao;
import com.example.stock_management_v1.data.StockRecord;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StockRecordRepo {
    private final StockRecordDao dao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final LiveData<List<StockRecord>> allStockRecords;
    enum daoOperations {INSERT, UPDATE, DELETE}

    public StockRecordRepo(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        dao = database.stockRecordDao();
        allStockRecords = dao.getAllStockRecords();
    }

    public void insertStockRecord (StockRecord stockRecord){
        asyncProductItemDaoOperations(stockRecord, daoOperations.INSERT.name());
    }

    public void updateStockRecord(StockRecord stockRecord){
        asyncProductItemDaoOperations(stockRecord, daoOperations.UPDATE.name());
    }

    public void deleteStockRecord(StockRecord stockRecord){
        asyncProductItemDaoOperations(stockRecord, daoOperations.DELETE.name());
    }

    public LiveData<List<StockRecord>> getAllStockRecordBasedOnCategoryId (int categoryId){
        return dao.getAllStockRecordsBasedOnCategoryId(categoryId);
    }

    public LiveData<List<StockRecord>> getAllStockRecordBasedOnSellerName (String sellerName){
        return dao.getAllRecordsBasedOnSellerName(sellerName);
    }

    public LiveData<List<StockRecord>> getAllStockRecords() {
        return allStockRecords;
    }

    private void asyncProductItemDaoOperations (StockRecord stockRecord, String operationName){
        executorService.execute(() -> {
            switch (operationName) {
                case "INSERT":
                    dao.insertStockRecord(stockRecord);
                    break;
                case "UPDATE":
                    dao.updateStockRecord(stockRecord);
                    break;
                case "DELETE":
                    dao.deleteStockRecord(stockRecord);
                default:
                    break;
            }
        });
    }
}
