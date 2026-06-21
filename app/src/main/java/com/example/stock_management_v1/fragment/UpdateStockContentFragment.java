package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.StockRecordListAdapter;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentUpdateStockContentBinding;
import com.example.stock_management_v1.databinding.StockRecordTableHeaderViewBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UpdateStockContentFragment extends Fragment implements StockRecordListAdapter.StockRecordAdapterListener {
    private static final String TAG = UpdateStockContentFragment.class.getSimpleName();
    private FragmentUpdateStockContentBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private StockItem stockItem;
    private List<ProductItem> productItems = new ArrayList<>();
    private StockRecordListAdapter adapter;
    private boolean isVariantsAvailable;
    
    private List<StockRecord> rawStockRecordsList = new ArrayList<>();
    private List<String> selectedItemTypes = new ArrayList<>();
    private List<String> allAvailableItemTypes = new ArrayList<>();

    public static UpdateStockContentFragment newInstance() {
        return new UpdateStockContentFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_update_stock_content, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        isVariantsAvailable = false;
        if (getArguments() != null) {
            stockItem = getArguments().getParcelable("STOCK.ITEM");
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkVariantsAvailability();
        fetchStockContent();
        fetchProductItem();
        setStockRecordItemTouchHelper();

        if (fragmentBinding.stockContentTableHeaderArea.itemTypeHeaderLayout != null) {
            fragmentBinding.stockContentTableHeaderArea.itemTypeHeaderLayout.setOnClickListener(v -> showItemTypeFilterDialog());
        }

        if (fragmentBinding.updateStockButton != null) {
            fragmentBinding.updateStockButton.setOnClickListener(v -> {
                if (!productItems.isEmpty() && stockItem != null){
                    openUpdateStockRecordForm();
                } else Log.d(TAG, "You don't have any products to add to stock," +
                        " Add products and try again");
            });
        }

        if (fragmentBinding.stockRecordSearchBar != null) {
            fragmentBinding.stockRecordSearchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String searchedText) {
                    fragmentBinding.stockRecordSearchBar.clearFocus();
                    fetchSearchedStockRecords(searchedText);
                    return  true;
                }

                @Override
                public boolean onQueryTextChange(String s) {
                    return false;
                }
            });
        }

        if (fragmentBinding.stockRecordSearchBar != null) {
            fragmentBinding.stockRecordSearchBar.setOnCloseListener(() -> {
                fragmentBinding.stockRecordSearchBar.clearFocus();
                fetchStockContent();
                return true;
            });
        }
    }

    private void fetchSearchedStockRecords (String sellerName){
        if (sellerName != null) {
            daoViewModel.getStockRecordsBasedOnSellerName(sellerName)
                    .observe(getViewLifecycleOwner(), this::onUiUpdate);
        } else {
            Log.d(TAG, "fetchSearchedStockRecords: Unable to search, No search Data found!!");
        }
    }

    private void fetchStockContent() {
        if (stockItem != null) {
            daoViewModel.getStockRecordsBasedOnCategoryId(stockItem.getId())
                    .observe(getViewLifecycleOwner(), this::onUiUpdate);
        } else {
            Log.d(TAG, "ERROR ! , Unable to fetch stock records");
        }
    }

    private void fetchProductItem() {
        if (stockItem != null) {
            Log.d(TAG, "fetchProductItem: Querying products for category ID: " + stockItem.getId() + " (" + stockItem.getName() + ")");
            daoViewModel.getProductItemBasedOnCategoryId(stockItem.getId())
                    .observe(getViewLifecycleOwner(), productItems -> {
                        this.productItems = (productItems != null && !productItems.isEmpty()) ? productItems : new ArrayList<>();
                        Log.d(TAG, "fetchProductItem: Received " + this.productItems.size() + " product items for category ID " + stockItem.getId());
                        if (!this.productItems.isEmpty()) {
                            for (ProductItem p : this.productItems) {
                                Log.d(TAG, "fetchProductItem: product: " + p.getProductItemCategory() + ", Types: " + p.getProductItemTypes());
                            }
                        }
                    });
        }
    }

    private void onUiUpdate(List<StockRecord> stockRecords) {
        Log.d(TAG, stockRecords.toString());
        Log.d(TAG, "UI Update Received");
        Collections.sort(stockRecords);
        this.rawStockRecordsList = stockRecords;

        List<String> newAvailableItemTypes = new ArrayList<>();
        for (StockRecord record : stockRecords) {
            if (record.getItemType() != null && !record.getItemType().trim().isEmpty() && !newAvailableItemTypes.contains(record.getItemType())) {
                newAvailableItemTypes.add(record.getItemType());
            }
        }
        Collections.sort(newAvailableItemTypes);

        if (!newAvailableItemTypes.equals(this.allAvailableItemTypes)) {
            this.allAvailableItemTypes = newAvailableItemTypes;
            this.selectedItemTypes = new ArrayList<>(this.allAvailableItemTypes);
        }

        applyFilter();
    }

    private void applyFilter() {
        List<StockRecord> filteredList = new ArrayList<>();
        for (StockRecord record : rawStockRecordsList) {
            if (record.getItemType() != null && selectedItemTypes.contains(record.getItemType())) {
                filteredList.add(record);
            }
        }
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed(filteredList);
        } else {
            initializeStockItemsAdapter(filteredList);
        }
    }

    private void showItemTypeFilterDialog() {
        if (allAvailableItemTypes.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "No item types available to filter", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        String[] items = new String[allAvailableItemTypes.size() + 1];
        items[0] = "Select All";
        for (int i = 0; i < allAvailableItemTypes.size(); i++) {
            items[i + 1] = allAvailableItemTypes.get(i);
        }

        boolean[] checkedItems = new boolean[items.length];
        boolean allSelected = selectedItemTypes.size() == allAvailableItemTypes.size();
        checkedItems[0] = allSelected;
        for (int i = 0; i < allAvailableItemTypes.size(); i++) {
            checkedItems[i + 1] = selectedItemTypes.contains(allAvailableItemTypes.get(i));
        }

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Filter by Item Type");
        builder.setMultiChoiceItems(items, checkedItems, new android.content.DialogInterface.OnMultiChoiceClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialogInterface, int which, boolean isChecked) {
                androidx.appcompat.app.AlertDialog alertDialog = (androidx.appcompat.app.AlertDialog) dialogInterface;
                android.widget.ListView listView = alertDialog.getListView();
                if (which == 0) {
                    for (int i = 0; i < checkedItems.length; i++) {
                        checkedItems[i] = isChecked;
                        listView.setItemChecked(i, isChecked);
                    }
                } else {
                    checkedItems[which] = isChecked;
                    if (!isChecked) {
                        checkedItems[0] = false;
                        listView.setItemChecked(0, false);
                    } else {
                        boolean allChecked = true;
                        for (int i = 1; i < checkedItems.length; i++) {
                            if (!checkedItems[i]) {
                                allChecked = false;
                                break;
                            }
                        }
                        if (allChecked) {
                            checkedItems[0] = true;
                            listView.setItemChecked(0, true);
                        }
                    }
                }
            }
        });

        builder.setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                selectedItemTypes.clear();
                for (int j = 1; j < checkedItems.length; j++) {
                    if (checkedItems[j]) {
                        selectedItemTypes.add(allAvailableItemTypes.get(j - 1));
                    }
                }
                applyFilter();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void checkVariantsAvailability (){
        StockRecordTableHeaderViewBinding headerArea = fragmentBinding.stockContentTableHeaderArea;
        if (stockItem != null) {
            isVariantsAvailable = stockItem.isVariantsAvailable();
            if (stockItem.isVariantsAvailable()) {
                headerArea.itemVariantHeader.setVisibility(View.VISIBLE);
            } else {
                headerArea.itemVariantHeader.setVisibility(View.GONE);
            }
        }
    }

    private void setStockRecordItemTouchHelper (){
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                StockRecord record = adapter.getStockRecord(position);

                new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext(), R.style.DeleteDialogTheme)
                        .setTitle("Delete Stock Record")
                        .setMessage("Are you sure you want to delete this stock record? This action cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            daoViewModel.deleteStockRecord(record);
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {
                            adapter.notifyItemChanged(position);
                        })
                        .setOnCancelListener(dialog -> {
                            adapter.notifyItemChanged(position);
                        })
                        .show();
            }
        }).attachToRecyclerView(fragmentBinding.stockRecordsList);
    }


    private void onAdapterResumed(List<StockRecord> stockRecords) {
        fragmentBinding.stockRecordsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockRecordsList.setAdapter(adapter);
        adapter.submitList(stockRecords);
    }

    private void initializeStockItemsAdapter(List<StockRecord> stockRecords) {
        Log.d(TAG, "Adapter Created");
        adapter = new StockRecordListAdapter(this, isVariantsAvailable, requireContext());
        fragmentBinding.stockRecordsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockRecordsList.setAdapter(adapter);
        adapter.submitList(stockRecords);
    }

    private void openUpdateStockRecordForm() {
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        setupFragment())
                .addToBackStack(null)
                .commit();
    }

    private Fragment setupFragment() {
        Fragment fragment = UpdateStockItemFormFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("PRODUCT.ITEM", productItems.get(0));
        bundle.putBoolean("STOCK.RECORD.IS.ADD.NEW.STOCK.RECORD", true);
        bundle.putParcelable("STOCK.ITEM", stockItem);
        fragment.setArguments(bundle);

        return fragment;
    }

    private void openEditStockRecordForm (StockRecord stockRecord){
        if (!productItems.isEmpty()){
            Log.d(TAG, stockRecord.toString());
            setupEditStockRecordForm(stockRecord);
        } else Log.d(TAG, "You don't have any products to add to stock," +
                " Add products and try again");
    }

    private void setupEditStockRecordForm(StockRecord stockRecord) {
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        setupEditFragment(stockRecord))
                .addToBackStack(null)
                .commit();
    }

    private Fragment setupEditFragment(StockRecord stockRecord) {
        Fragment fragment = UpdateStockItemFormFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("PRODUCT.ITEM", productItems.get(0));
        bundle.putBoolean("STOCK.RECORD.IS.ADD.NEW.STOCK.RECORD", false);
        bundle.putParcelable("STOCK.RECORD", stockRecord);
        bundle.putParcelable("STOCK.ITEM", stockItem);
        fragment.setArguments(bundle);

        return fragment;
    }

    @Override
    public void getStockRecord(StockRecord stockRecord) {
        openEditStockRecordForm(stockRecord);
    }
}
