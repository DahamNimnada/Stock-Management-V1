package com.example.stock_management_v1.viewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.stock_management_v1.dao.repository.ProductItemRepo;
import com.example.stock_management_v1.dao.repository.StockItemRepo;
import com.example.stock_management_v1.dao.repository.StockRecordRepo;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;

import java.util.List;

public class DaoViewModel extends AndroidViewModel {

    private final StockItemRepo stockItemRepo;
    private final ProductItemRepo productItemRepo;
    private final StockRecordRepo stockRecordRepo;
    private final LiveData<List<StockItem>> stockItemList;
    private final LiveData<List<ProductItem>> allProductItems;
    private final LiveData<List<StockRecord>> allStockRecords;
    public DaoViewModel(@NonNull Application application) {
        super(application);
        this.stockItemRepo = new StockItemRepo(application);
        this.productItemRepo = new ProductItemRepo(application);
        this.stockRecordRepo = new StockRecordRepo(application);
        this.stockItemList = stockItemRepo.getStockItemList();
        this.allProductItems = productItemRepo.getAllProductItems();
        this.allStockRecords = stockRecordRepo.getAllStockRecords();
    }

    public void insertStockItem (StockItem stockItem) {
        stockItemRepo.insert(stockItem);
    }

    public void updateStockItem (StockItem stockItem) {
        stockItemRepo.update(stockItem);
    }

    public LiveData<List<StockItem>> getStockItemsBasedOnName (String stockName) {
        return stockItemRepo.getStockItemsBasedOnName(stockName);
    }

    public LiveData<List<StockItem>> getStockItemsBasedOnId (int id) {
        return stockItemRepo.getStockItemsBasedOnId(id);
    }

    public LiveData<List<StockItem>> getStockItemList() {
        return stockItemList;
    }

    public void insertProductItem (ProductItem productItem){
        productItemRepo.insertProductItem(productItem);
    }

    public void updateProductItem (ProductItem productItem){
        productItemRepo.updateProductItem(productItem);
    }

    public LiveData<List<ProductItem>> getProductItemBasedOnCategory (String category){
        return productItemRepo.getProductItemsBasedOnCategory(category);
    }

    public LiveData<List<ProductItem>> getProductItemBasedOnCategoryId (int categoryId){
        return productItemRepo.getProductItemsBasedOnCategoryId(categoryId);
    }

    public void insertStockRecord (StockRecord stockRecord){
        stockRecordRepo.insertStockRecord(stockRecord);
    }

    public void updateStockRecord (StockRecord stockRecord){
        stockRecordRepo.updateStockRecord(stockRecord);
    }

    public void deleteStockRecord (StockRecord stockRecord){
        stockRecordRepo.deleteStockRecord(stockRecord);
    }

    public void deleteStockItem (StockItem stockItem){
        stockItemRepo.deleteStockItem(stockItem);
    }

    public void deleteProductItem (ProductItem productItem){
        productItemRepo.deleteProductItem(productItem);
    }

    public LiveData<List<StockRecord>> getStockRecordsBasedOnCategoryId (int categoryId){
        return stockRecordRepo.getAllStockRecordBasedOnCategoryId(categoryId);
    }

    public LiveData<List<StockRecord>> getStockRecordsBasedOnSellerName (String sellerName){
        return stockRecordRepo.getAllStockRecordBasedOnSellerName(sellerName);
    }

    public LiveData<List<ProductItem>> getAllProductItems() {
        return allProductItems;
    }

    public LiveData<List<StockRecord>> getAllStockRecords() {
        return allStockRecords;
    }
}
