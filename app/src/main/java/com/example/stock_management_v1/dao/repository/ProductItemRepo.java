package com.example.stock_management_v1.dao.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.stock_management_v1.dao.AppDatabase;
import com.example.stock_management_v1.dao.interfaces.ProductItemDao;
import com.example.stock_management_v1.data.ProductItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductItemRepo {
    private final ProductItemDao dao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final LiveData<List<ProductItem>> allProductItems;
    enum daoOperations {INSERT, UPDATE, DELETE}

    public ProductItemRepo(Application application) {
        AppDatabase appDatabase = AppDatabase.getInstance(application);
        dao = appDatabase.productItemDao();
        allProductItems = dao.getAllProductItems();
    }

    public void insertProductItem (ProductItem productItem) {
        asyncProductItemDaoOperations(productItem, daoOperations.INSERT.name());
    }

    public void updateProductItem (ProductItem productItem) {
        asyncProductItemDaoOperations(productItem, daoOperations.UPDATE.name());
    }

    public void deleteProductItem (ProductItem productItem) {
        asyncProductItemDaoOperations(productItem, daoOperations.DELETE.name());
    }

    public LiveData<List<ProductItem>> getProductItemsBasedOnCategory (String category) {
        return dao.getProductItemsBasedOnCategory(category);
    }

    public LiveData<List<ProductItem>> getProductItemsBasedOnCategoryId (int categoryId) {
        return dao.getProductItemsBasedOnCategoryId(categoryId);
    }

    public LiveData<List<ProductItem>> getAllProductItems() {
        return allProductItems;
    }

    private void asyncProductItemDaoOperations (ProductItem productItem, String operationName){
        executorService.execute(() -> {
            switch (operationName) {
                case "INSERT":
                    dao.insertProductItem(productItem);
                    break;
                case "UPDATE":
                    dao.updateProductItem(productItem);
                    break;
                case "DELETE":
                    dao.deleteProductItem(productItem);
                default:
                    break;
            }
        });
    }
}
