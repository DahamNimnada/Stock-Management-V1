package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.SalesDetailItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentSingleStockVariantSalesDetailsViewBinding;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SingleStockVariantSalesDetailsViewFragment extends Fragment {

    private static final String TAG = SingleStockVariantSalesDetailsViewFragment.class.getSimpleName();
    private FragmentSingleStockVariantSalesDetailsViewBinding fragmentBinding;
    private List<StockRecord> variantBasedStockRecords;
    private List<String> availableProducts;

    public static SingleStockVariantSalesDetailsViewFragment newInstance() {
        return new SingleStockVariantSalesDetailsViewFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_single_stock_variant_sales_details_view, container, false);
        if (getArguments() != null) {
            variantBasedStockRecords = getArguments().getParcelableArrayList("STOCK.RECORD");
            availableProducts = getArguments().getStringArrayList("AVAILABLE.PRODUCTS");
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (variantBasedStockRecords != null && availableProducts != null)
            Log.d(TAG, "onViewCreated: " + getFullSalesDetailForVariant());
    }

    private List<SalesDetailItem> getFullSalesDetailForVariant (){
        List<SalesDetailItem> salesDetailItems = new ArrayList<>();
        for (String productName : availableProducts) {
            salesDetailItems.add(getSalesDetailItem(productName));
        }
        return salesDetailItems;
    }

    private List<StockRecord> getProductBasedStockRecords (String productName){
        return variantBasedStockRecords.stream().filter(stockRecord ->
                productName.equals(stockRecord.getItemType())).collect(Collectors.toList());
    }

    private List<Double> getProductBasedStockRecordsCostDetails (List<StockRecord> stockRecords){
        return stockRecords.stream().filter(stockRecord ->
                !stockRecord.getItemVariant().equals("Out of stock"))
                .map(StockRecord::getItemCost).collect(Collectors.toList());
    }

    private List<Double> getProductBasedStockRecordsSalesDetails (List<StockRecord> stockRecords){
        return stockRecords.stream().filter(stockRecord ->
                stockRecord.getItemVariant().equals("Sold") &&
                        !stockRecord.isGiftedAndNotSold())
                .map(StockRecord::getItemSellingPrice).collect(Collectors.toList());
    }

    private BigDecimal getTotalValue (List<Double> listToCalculate){
        BigDecimal  calculatedValue = BigDecimal.ZERO;
        for (Double value : listToCalculate) {
            calculatedValue = calculatedValue.add(BigDecimal.valueOf(value));
        }
        return calculatedValue;
    }

    private BigDecimal getProfitForTheProduct (BigDecimal cost, BigDecimal sales){
        return sales.subtract(cost);
    }

    private SalesDetailItem getSalesDetailItem (String productName){
        List<StockRecord> productBasedStockRecord = getProductBasedStockRecords(productName);
        List<Double> productBasedStockRecordCostDetails =
                getProductBasedStockRecordsCostDetails(productBasedStockRecord);
        List<Double> productBasedStockRecordsSalesDetails =
                getProductBasedStockRecordsSalesDetails(productBasedStockRecord);
        BigDecimal totalCost = getTotalValue(productBasedStockRecordCostDetails);
        BigDecimal totalSales = getTotalValue(productBasedStockRecordsSalesDetails);
        BigDecimal profit = getProfitForTheProduct(totalCost, totalSales);
        return new SalesDetailItem(productName, totalCost, totalSales, profit);
    }
}
