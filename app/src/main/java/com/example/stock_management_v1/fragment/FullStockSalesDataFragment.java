package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentFullStockSalesDataBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

public class FullStockSalesDataFragment extends Fragment {
    private FragmentFullStockSalesDataBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private boolean isProfitCalculatedBasedOnCost;

    public static FullStockSalesDataFragment newInstance() {
        return new FullStockSalesDataFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_full_stock_sales_data, container, false);
        daoViewModel = new ViewModelProvider(this).get(DaoViewModel.class);
        if (getArguments() != null) {
            isProfitCalculatedBasedOnCost =
                    getArguments().getBoolean("PROFIT.OPTION.IS.COST", true);
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        daoViewModel.getAllStockRecords().observe(getViewLifecycleOwner(), this::onUIUpdateReceived);
    }

    private void onUIUpdateReceived (List<StockRecord> stockRecords){
        List<Double> productBasedStockRecordCostDetails =
                getProductBasedStockRecordsCostDetails(stockRecords);
        List<Double> productBasedStockRecordsSalesDetails =
                getProductBasedStockRecordsSalesDetails(stockRecords);
        BigDecimal totalCost = getTotalValue(productBasedStockRecordCostDetails);
        BigDecimal totalSales = getTotalValue(productBasedStockRecordsSalesDetails);
        BigDecimal profit = getProfitForTheProduct(totalCost, totalSales);

        fragmentBinding.fullCostOfTheStock.
                setText(getFormattedCostString(getFormattedStringValue(totalCost)));
        fragmentBinding.soldAmount.
                setText(getFormattedSalesString(getFormattedStringValue(totalSales)));
        fragmentBinding.profit.setText(getFormattedProfitString(getFormattedStringValue(profit)));

        addColorBasedProfit(fragmentBinding.profit, profit);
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

    private String getFormattedCostString (String value){
        return String.format(requireActivity()
                .getString(R.string.total_cost_of_the_stock_formatted_text), value);
    }

    private String getFormattedSalesString (String value){
        return String.format(requireActivity()
                .getString(R.string.total_sold_amount_formatted_text), value);
    }

    private String getFormattedProfitString (String value){
        return String.format(requireActivity()
                .getString(R.string.total_profit_formatted_text), value);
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
