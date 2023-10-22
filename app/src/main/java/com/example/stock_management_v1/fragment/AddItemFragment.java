package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.databinding.FragmentAddNewItemBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddItemFragment extends Fragment {

    private final static String TAG = AddItemFragment.class.getSimpleName();
    private FragmentAddNewItemBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private List<String> stockItemsNamesList;
    private boolean createNewStockItem;
    private StockItem editStockItem;

    public static AddItemFragment newInstance() {
        return new AddItemFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.
                inflate(inflater, R.layout.fragment_add_new_item, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        if (getArguments() != null) {
            stockItemsNamesList = getArguments().getStringArrayList("STOCK.ITEM.NAME.LIST");
            createNewStockItem = getArguments()
                    .getBoolean("STOCK.ITEM.ADD.NEW.STOCK.ITEM", true);
            editStockItem = getArguments().getParcelable("STOCK.ITEM");
        } else {
            stockItemsNamesList = new ArrayList<>();
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (!createNewStockItem && editStockItem != null) setupStockItemData();

        fragmentBinding.switchCompact.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (isChecked) {
                fragmentBinding.variantsView.setVisibility(View.VISIBLE);
            } else {
                fragmentBinding.variantsView.setVisibility(View.GONE);
            }
        });

        fragmentBinding.newVariantButton.setOnClickListener(v -> {
            addNewVariantForm();
            fragmentBinding.newItemScrollView.postDelayed(() ->
                    fragmentBinding.newItemScrollView.fullScroll(View.FOCUS_DOWN), 100);
        });

        fragmentBinding.nextButton.setOnClickListener(v -> {
            if (!fragmentBinding.itemNameEditText.getText().toString().isEmpty()) {
                Log.d(TAG, getStockItem().toString());
                if (createNewStockItem) {
                    insertStockItemAndProceed();
                } else {
                    updateStockItemAndProceed();
                }
            } else {
                Log.d(TAG, "Empty Item Name !!");
            }
        });
    }

    private void setupStockItemData() {
        fragmentBinding.header.setText(getString(R.string.update_item_text));
        fragmentBinding.nextButtonText.
                setText(getString(R.string.add_product_item_fragment_finish_process_text));
        fragmentBinding.itemNameEditText.setText(editStockItem.getName());
        fragmentBinding.switchCompact.setChecked(editStockItem.isVariantsAvailable());
        if (editStockItem.isVariantsAvailable() && !editStockItem.getVariants().isEmpty()) {
            fragmentBinding.variantsView.setVisibility(View.VISIBLE);
            setVariants(editStockItem.getVariants());
        } else {
            fragmentBinding.variantsView.setVisibility(View.GONE);
        }
    }

    private void setVariants(List<String> variants) {
        final View unnecessaryView = fragmentBinding.variantsFormList.getChildAt(0);
        fragmentBinding.variantsFormList.removeView(unnecessaryView);
        for (String variant : variants) {
            addEditNewVariantForm(variant);
        }
    }

    private void insertStockItemAndProceed() {
        if (checkIfEnteredItemNameAlreadyExists(
                fragmentBinding.itemNameEditText.getText().toString())) {
            daoViewModel.insertStockItem(getStockItem());
            startNewProductFragment(fragmentBinding.itemNameEditText.getText().toString());
        } else {
            Log.d(TAG, "Item Already Exists !!");
        }
    }

    private void updateStockItemAndProceed() {
        daoViewModel.updateStockItem(getStockItem());
        getParentFragmentManager().popBackStack();

    }

    private boolean checkIfEnteredItemNameAlreadyExists(String stockItemName) {
        return !stockItemsNamesList.contains(stockItemName.toLowerCase());
    }

    private void startNewProductFragment(String categoryName) {
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().
                                requireViewById(R.id.fragment_container_view).getId(),
                        getNewProductFragment(categoryName), "manage_items_fragment_2")
                .commit();
    }

    private Fragment getNewProductFragment(String categoryName) {
        Fragment fragment = AddProductItemFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putString("PRODUCT.CATEGORY", categoryName);
        bundle.putBoolean("PRODUCT.CREATE.NEW.PRODUCT", true);
        fragment.setArguments(bundle);
        return fragment;
    }

    private void addNewVariantForm() {
        final View variantView = View.
                inflate(requireActivity(), R.layout.add_item_variant, null);

        RelativeLayout.LayoutParams layoutParams =
                new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) requireActivity().getResources().getDimension(R.dimen.margin_small);
        layoutParams.setMargins(0, margin, 0, margin);
        variantView.setLayoutParams(layoutParams);
        LinearLayout formCloseButton = variantView.findViewById(R.id.formCloseButton);
        formCloseButton.setVisibility(View.VISIBLE);
        formCloseButton.setOnClickListener(v -> removeVariantForm(variantView));

        fragmentBinding.variantsFormList.addView(variantView);
    }

    private void addEditNewVariantForm(String variant) {
        final View variantView = View.
                inflate(requireActivity(), R.layout.add_item_variant, null);

        RelativeLayout.LayoutParams layoutParams =
                new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) requireActivity().getResources().getDimension(R.dimen.margin_small);
        layoutParams.setMargins(0, margin, 0, margin);
        variantView.setLayoutParams(layoutParams);
        LinearLayout formCloseButton = variantView.findViewById(R.id.formCloseButton);
        EditText editText = variantView.findViewById(R.id.itemNameEditText);
        formCloseButton.setVisibility(View.VISIBLE);
        formCloseButton.setOnClickListener(v -> removeVariantForm(variantView));
        editText.setText(variant);

        fragmentBinding.variantsFormList.addView(variantView);
    }

    private void removeVariantForm(View view) {
        fragmentBinding.variantsFormList.removeView(view);
    }

    private StockItem getStockItem() {
        StockItem stockItem = new StockItem(fragmentBinding.itemNameEditText.getText().toString(),
                fragmentBinding.switchCompact.isChecked()
                        && !getVariantsList().isEmpty(),
                fragmentBinding.switchCompact.isChecked() ? getVariantsList() : new ArrayList<>());

        if (!createNewStockItem && editStockItem != null) stockItem.setId(editStockItem.getId());

        return stockItem;
    }

    private List<String> getVariantsList() {
        List<String> variantList = new ArrayList<>();
        LinearLayout variantFormList = fragmentBinding.variantsFormList;
        for (int parentItemCount = 0;
             parentItemCount < variantFormList.getChildCount(); parentItemCount++) {
            if (variantFormList.getChildAt(parentItemCount) instanceof RelativeLayout) {
                RelativeLayout parentLayout =
                        (RelativeLayout) variantFormList.getChildAt(parentItemCount);
                for (int childItemCount = 0;
                     childItemCount < parentLayout.getChildCount(); childItemCount++) {
                    if (parentLayout.getChildAt(childItemCount) instanceof EditText) {
                        EditText editText = (EditText) parentLayout.getChildAt(childItemCount);
                        if (!editText.getText().toString().isEmpty()) {
                            variantList.add(editText.getText().toString());
                        }
                    }
                }
            }
        }
        return variantList;
    }
}
