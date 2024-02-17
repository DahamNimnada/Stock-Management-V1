package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.SalesDetailItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentSingleStockVariantSalesDetailsViewBinding;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SingleStockVariantSalesDetailsViewFragment extends Fragment {

    private static final String TAG = SingleStockVariantSalesDetailsViewFragment.class.getSimpleName();
    private FragmentSingleStockVariantSalesDetailsViewBinding fragmentBinding;
    private List<StockRecord> variantBasedStockRecords;
    private List<String> availableProducts;
    private boolean isProfitCalculatedBasedOnCost;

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
            isProfitCalculatedBasedOnCost =
                    getArguments().getBoolean("PROFIT.OPTION.IS.COST", true);
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (variantBasedStockRecords != null && availableProducts != null) {
            renderVariantBasedSalesDetails(getFullSalesDetailForVariant());
            Log.d(TAG, "onViewCreated: " + getFullSalesDetailForVariant());
        } else {
            Log.d(TAG, "onViewCreated: Null variants and products");
        }
    }

    private void renderVariantBasedSalesDetails (List<SalesDetailItem> salesDetailItems){
        for (SalesDetailItem item : salesDetailItems) {
            if (item != null) addNewSalesDetailView(item);
        }
    }

    private void addNewSalesDetailView (SalesDetailItem salesDetailItem){
        final View productSalesDetailView =
                View.inflate(requireActivity(), R.layout.single_sales_item, null);
        TextView productName = productSalesDetailView.findViewById(R.id.productName);
        TextView totalCost = productSalesDetailView.findViewById(R.id.totalCost);
        TextView totalSales = productSalesDetailView.findViewById(R.id.totalSales);
        TextView totalProfit = productSalesDetailView.findViewById(R.id.profitOrLoss);

        if (salesDetailItem.getProductName() != null) productName.setText(salesDetailItem.getProductName());
        else productName.setText(R.string.calculation_error_text_value);
        if (salesDetailItem.getTotalCost() != null)
            totalCost.setText(getFormattedStringValue(salesDetailItem.getTotalCost()));
        else totalCost.setText(R.string.calculation_error_text_value);
        if (salesDetailItem.getTotalSales() != null)
            totalSales.setText(getFormattedStringValue(salesDetailItem.getTotalSales()));
        else totalSales.setText(R.string.calculation_error_text_value);
        if (salesDetailItem.getProfit() != null)
            totalProfit.setText(getFormattedStringValue(salesDetailItem.getProfit()));
        else totalProfit.setText(R.string.calculation_error_text_value);

        addColorBasedProfit(totalProfit, salesDetailItem.getProfit());
        
        fragmentBinding.productSalesDetailList.addView(productSalesDetailView);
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
        return isProfitCalculatedBasedOnCost ? stockRecords.stream().filter(stockRecord ->
                !stockRecord.getStockAvailability().equals("Out of stock"))
                .map(StockRecord::getItemCost).collect(Collectors.toList()) :
                stockRecords.stream().filter(stockRecord ->
                        !stockRecord.getStockAvailability().equals("Out of stock"))
                .map(StockRecord::getItemMarketValue).collect(Collectors.toList());
    }

    private List<Double> getProductBasedStockRecordsSalesDetails (List<StockRecord> stockRecords){
        return stockRecords.stream().filter(stockRecord ->
                stockRecord.getStockAvailability().equals("Sold") &&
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

    private String getFormattedStringValue (BigDecimal bigDecimal){
        bigDecimal = bigDecimal.setScale(2, RoundingMode.DOWN);
        DecimalFormat decimalFormat = new DecimalFormat();
        decimalFormat.setMaximumFractionDigits(2);
        decimalFormat.setMinimumFractionDigits(0);
        decimalFormat.setGroupingUsed(false);
        return "Rs " + decimalFormat.format(bigDecimal);
    }

    private void addColorBasedProfit (TextView textView, BigDecimal bigDecimal){
        if (textView != null && bigDecimal != null) {
            if (bigDecimal.compareTo(BigDecimal.ZERO) > 0) {
                textView.setTextColor(requireActivity().getColor(R.color.nephritisGreen));
            } else {
                textView.setTextColor(requireActivity().getColor(R.color.warningRed));
            }
        }
    }
}
