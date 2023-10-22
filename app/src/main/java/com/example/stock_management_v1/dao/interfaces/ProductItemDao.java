package com.example.stock_management_v1.dao.interfaces;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stock_management_v1.data.ProductItem;

import java.util.List;

@Dao
public interface ProductItemDao {
    @Insert
    void insertProductItem(ProductItem productItem);

    @Update
    void updateProductItem(ProductItem productItem);

    @Delete
    void deleteProductItem(ProductItem productItem);

    @Query("SELECT * FROM product_item")
    LiveData<List<ProductItem>> getAllProductItems();

    @Query(value = "SELECT * FROM product_item WHERE product_stock_category = :productCategoryName")
    LiveData<List<ProductItem>> getProductItemsBasedOnCategory (String productCategoryName);

    @Query(value = "SELECT * FROM product_item WHERE product_stock_category_id = :productCategoryId")
    LiveData<List<ProductItem>> getProductItemsBasedOnCategoryId (int productCategoryId);
}
