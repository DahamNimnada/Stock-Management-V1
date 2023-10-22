package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentUpdateStockItemFormBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UpdateStockItemFormFragment extends Fragment {
    private static final String TAG = UpdateStockItemFormFragment.class.getSimpleName();
    private FragmentUpdateStockItemFormBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private ProductItem productItem;
    private boolean isAddNewStockRecord;
    private StockRecord editStockRecord;
    private final List<String> stockTypes =
            new ArrayList<>(Arrays.asList("In stock", "Out of stock", "Sold"));
    private StockItem stockItem;

    public static UpdateStockItemFormFragment newInstance() {
        return new UpdateStockItemFormFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_update_stock_item_form, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        if (getArguments() != null) {
            productItem = getArguments().getParcelable("PRODUCT.ITEM");
            isAddNewStockRecord = getArguments().
                    getBoolean("STOCK.RECORD.IS.ADD.NEW.STOCK.RECORD", true);
            editStockRecord = getArguments().getParcelable("STOCK.RECORD");
            stockItem = getArguments().getParcelable("STOCK.ITEM");
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setItemTypeSpinnerData();
        setStockItemTypeSpinnerData();
        if (stockItem != null && stockItem.isVariantsAvailable()) {
            fragmentBinding.itemVariantSelectorContainer.setVisibility(View.VISIBLE);
            setStockItemVariantSpinnerData();
        } else fragmentBinding.itemVariantSelectorContainer.setVisibility(View.GONE);

        if (!isAddNewStockRecord && editStockRecord != null) setupEditRecordData();

        fragmentBinding.backButton.setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        fragmentBinding.finishProcessButton.setOnClickListener(v -> {
            if (!fragmentBinding.itemNoEditText.getText().toString().isEmpty()) {
                if (isAddNewStockRecord) {
                    saveStockRecord();
                } else {
                    updateStockRecord();
                }
            } else Log.d(TAG, "Record cannot have a empty number");
        });
    }

    private void saveStockRecord (){
        if (productItem != null && stockItem != null) {
            Log.d(TAG, getStockRecord().toString());
            daoViewModel.insertStockRecord(getStockRecord());
            getParentFragmentManager().popBackStack();
        } else {
            Log.d(TAG, "Failed to store this record");
        }
    }

    private void updateStockRecord (){
        if (productItem != null && stockItem != null) {
            Log.d(TAG, getStockRecord().toString());
            daoViewModel.updateStockRecord(getStockRecord());
            getParentFragmentManager().popBackStack();
        } else {
            Log.d(TAG, "Failed to update this record");
        }
    }

    private void setupEditRecordData (){
        fragmentBinding.itemNoEditText.setText(String.valueOf(editStockRecord.getItemNumber()));
        fragmentBinding.itemDateEditText.setText(editStockRecord.getDate());
        fragmentBinding.itemSellerNameEditText.setText(editStockRecord.getSeller());
        fragmentBinding.itemWeightEditText.setText(String.valueOf(editStockRecord.getItemWeight()));
        fragmentBinding.itemStoneNameEditText.setText(String.valueOf(editStockRecord.getStoneName()));
        fragmentBinding.itemImageUrlEditText.setText(editStockRecord.getItemImageUrl());
        fragmentBinding.itemCostEditText.setText(String.valueOf(editStockRecord.getItemCost()));
        fragmentBinding.itemSellingPriceEditText
                .setText(String.valueOf(editStockRecord.getItemSellingPrice()));
        fragmentBinding.itemSoldDateEditText.setText(editStockRecord.getItemSoldDate());
        fragmentBinding.itemInvoiceNoEditText.setText(editStockRecord.getInvoiceNumber());
        fragmentBinding.switchCompact.setChecked(editStockRecord.isGiftedAndNotSold());
        setSpinnerSelectedItems();
    }

    private void setSpinnerSelectedItems(){
        if (productItem != null) fragmentBinding.itemTypeSpinner.
                setText(editStockRecord.getItemType(), false);

        if (stockItem != null && stockItem.isVariantsAvailable())
            fragmentBinding.itemVariantSpinner.
                setText(editStockRecord.getItemVariant(), false);

        fragmentBinding.itemStockTypeSpinner.
                setText(editStockRecord.getStockAvailability(), false);
    }

    private StockRecord getStockRecord (){
        boolean variantAvailability =
                stockItem.isVariantsAvailable();
        StockRecord stockRecord =  new StockRecord(
                productItem.getProductCategoryId(),
                productItem.getProductItemCategory(),
                getIntFromString(fragmentBinding.itemNoEditText.getText().toString()),
                getStringValue(fragmentBinding.itemDateEditText.getText().toString()),
                getStringValue(fragmentBinding.itemSellerNameEditText.getText().toString()),
                getStringValue(fragmentBinding.itemTypeSpinner.getText().toString()),
                getDoubleFromString(fragmentBinding.itemWeightEditText.getText().toString()),
                getStringValue(fragmentBinding.itemStoneNameEditText.getText().toString()),
                getStringValue(fragmentBinding.itemImageUrlEditText.getText().toString()),
                getStringValue(fragmentBinding.itemStockTypeSpinner.getText().toString()),
                getDoubleFromString(fragmentBinding.itemCostEditText.getText().toString()),
                getDoubleFromString(fragmentBinding.itemSellingPriceEditText.getText().toString()),
                getStringValue(fragmentBinding.itemSoldDateEditText.getText().toString()),
                getStringValue(fragmentBinding.itemInvoiceNoEditText.getText().toString()),
                fragmentBinding.switchCompact.isChecked(),
                variantAvailability,
                variantAvailability ? getStringValue(fragmentBinding.itemVariantSpinner
                        .getText().toString()) : "");

        if (!isAddNewStockRecord && editStockRecord != null)
            stockRecord.setId(editStockRecord.getId());

        return stockRecord;
    }

    private void setItemTypeSpinnerData (){
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireActivity(), R.layout.dropdown_list_item,
                        productItem != null ? productItem.getProductItemTypes() : new ArrayList<>());
        if (productItem != null) fragmentBinding.itemTypeSpinner.setText(productItem.getProductItemTypes().get(0));
        fragmentBinding.itemTypeSpinner.setAdapter(adapter);
    }

    private void setStockItemTypeSpinnerData (){
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireActivity(), R.layout.dropdown_list_item, stockTypes);
        fragmentBinding.itemStockTypeSpinner.setText(stockTypes.get(0));
        fragmentBinding.itemStockTypeSpinner.setAdapter(adapter);
    }

    private void setStockItemVariantSpinnerData (){
        fragmentBinding.itemVariantSelectorContainer.setVisibility(View.VISIBLE);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireActivity(), R.layout.dropdown_list_item,
                        stockItem.getVariants());
        if (stockItem != null) fragmentBinding.itemVariantSpinner.setText(stockItem.getVariants().get(0));
        fragmentBinding.itemVariantSpinner.setAdapter(adapter);
    }

    private int getIntFromString (String string){
        return !string.isEmpty() ? Integer.parseInt(string) : 0;
    }
    private double getDoubleFromString (String string){
        return !string.isEmpty() ? Double.parseDouble(string) : 0d;
    }

    private String getStringValue (String stringValue) {
        return !stringValue.isEmpty() ? stringValue : "";
    }
}
