package com.example.stock_management_v1.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
    private StockItem gemStockItem;
    private Dialog dialog;
    private boolean searchableStoneSpinnerAvailability;
    private ActivityResultLauncher<Intent> updateStockActivityResultLauncher;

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
        setUpdateStockActivityResultLauncher();
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        daoViewModel.getStockItemsBasedOnName("Gems")
                .observe(getViewLifecycleOwner(), this::saveGemStockRecord);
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

        fragmentBinding.itemStoneNameSearch.setOnClickListener( v -> openSearchableStoneDialog());
        fragmentBinding.itemImageUrlText.setOnClickListener(this::startStockImageSelectionProcess);
    }

    private void startStockImageSelectionProcess (View view){
        Intent intent =
                new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        updateStockActivityResultLauncher.launch(intent);
    }

    private void setUpdateStockActivityResultLauncher (){
        updateStockActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri selectedImage = data.getData();
                            saveSelectedStockImagePath(selectedImage);
                        } else {
                            Toast.makeText(requireContext(),
                                    "Canceled", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(requireContext(),
                                "Canceled", Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void saveSelectedStockImagePath (Uri imageUri){
        fragmentBinding.itemImageUrlText.setText(requireContext()
                .getString(R.string.update_stock_content_header_item_image_text));
        String base64Image = convertUriToBase64(imageUri);
        fragmentBinding.itemImageUrlText.setTag(base64Image);
    }

    private String convertUriToBase64(Uri uri) {
        try {
            java.io.InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) {
                inputStream.close();
            }
            if (originalBitmap == null) {
                return "";
            }

            // Resize bitmap to a reasonable size (e.g. max width/height of 500px)
            int maxSize = 500;
            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();
            if (width > maxSize || height > maxSize) {
                float bitmapRatio = (float) width / (float) height;
                if (bitmapRatio > 1) {
                    width = maxSize;
                    height = (int) (width / bitmapRatio);
                } else {
                    height = maxSize;
                    width = (int) (height * bitmapRatio);
                }
                originalBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);
            }

            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            originalBitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream);
            byte[] byteArray = outputStream.toByteArray();
            return android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);
        } catch (Exception e) {
            Log.e(TAG, "Failed to convert Uri to Base64: " + e.getMessage());
            Toast.makeText(requireContext(), "Failed to process image.", Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    private String getRealPathFromURI(Uri contentURI) {
        Cursor cursor = requireContext().getContentResolver()
                .query(contentURI, null, null, null, null);
        String path = "";
        if (cursor != null) {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            path = cursor.getString(idx);
            cursor.close();
        }
        return path;
    }

    private void saveGemStockRecord (List<StockItem> stockItems){
        if (!stockItems.isEmpty()) {
            this.gemStockItem = stockItems.get(0);
            setStoneTypeInputOption();
        } else {
            fragmentBinding.stoneNameEditTextContainer.setVisibility(View.VISIBLE);
            fragmentBinding.stoneNameSearchContainer.setVisibility(View.GONE);
            searchableStoneSpinnerAvailability = false;
            if (!isAddNewStockRecord) {
                fragmentBinding.itemStoneNameEditText.setText(String.valueOf(editStockRecord.getStoneName()));
            }
            Log.d(TAG, "saveGemStockRecord: No gem stock found!");
        }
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
        fragmentBinding.itemImageUrlText.setText(
                editStockRecord.getItemImageUrl().isEmpty() ?
                        requireContext().getString(R.string.select_image_text) :
                        requireContext()
                                .getString(R.string.update_stock_content_header_item_image_text));
        fragmentBinding.itemImageUrlText.setTag(editStockRecord.getItemImageUrl());
        fragmentBinding.itemCostEditText.setText(String.valueOf(editStockRecord.getItemCost()));
        fragmentBinding.itemSellingPriceEditText
                .setText(String.valueOf(editStockRecord.getItemSellingPrice()));
        fragmentBinding.itemMarketValueEditText
                .setText(String.valueOf(editStockRecord.getItemMarketValue()));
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
                searchableStoneSpinnerAvailability ?
                        getStringValue(fragmentBinding.itemStoneNameSearch.getText().toString())
                        : getStringValue(fragmentBinding.itemStoneNameEditText.getText().toString()),
                getStringValue((String) fragmentBinding.itemImageUrlText.getTag()),
                getStringValue(fragmentBinding.itemStockTypeSpinner.getText().toString()),
                getDoubleFromString(fragmentBinding.itemCostEditText.getText().toString()),
                getDoubleFromString(fragmentBinding.itemSellingPriceEditText.getText().toString()),
                getStringValue(fragmentBinding.itemSoldDateEditText.getText().toString()),
                getStringValue(fragmentBinding.itemInvoiceNoEditText.getText().toString()),
                fragmentBinding.switchCompact.isChecked(),
                variantAvailability,
                variantAvailability ? getStringValue(fragmentBinding.itemVariantSpinner
                        .getText().toString()) : "",
                getDoubleFromString(fragmentBinding.itemMarketValueEditText.getText().toString()));

        if (!isAddNewStockRecord && editStockRecord != null)
            stockRecord.setId(editStockRecord.getId());

        return stockRecord;
    }

    private void setItemTypeSpinnerData (){
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireActivity(), R.layout.dropdown_list_item,
                        productItem != null ? productItem.getProductItemTypes() : new ArrayList<>());
        if (productItem != null && !productItem.getProductItemTypes().isEmpty()) fragmentBinding.itemTypeSpinner.setText(productItem.getProductItemTypes().get(0));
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

    private void setStoneTypeInputOption (){
        if (gemStockItem.isVariantsAvailable() && !gemStockItem.getVariants().isEmpty()) {
            fragmentBinding.stoneNameEditTextContainer.setVisibility(View.GONE);
            fragmentBinding.stoneNameSearchContainer.setVisibility(View.VISIBLE);
            searchableStoneSpinnerAvailability = true;
            if (!isAddNewStockRecord) {
                gemStockItem.getVariants().add(String.valueOf(editStockRecord.getStoneName()));
                fragmentBinding.itemStoneNameSearch.setText(String.valueOf(editStockRecord.getStoneName()));
            }
        } else {
            fragmentBinding.stoneNameEditTextContainer.setVisibility(View.VISIBLE);
            fragmentBinding.stoneNameSearchContainer.setVisibility(View.GONE);
            searchableStoneSpinnerAvailability = false;
            if (!isAddNewStockRecord) {
                fragmentBinding.itemStoneNameEditText.setText(String.valueOf(editStockRecord.getStoneName()));
            }
        }
    }

    private void openSearchableStoneDialog (){
        dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_searchable_spinner);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(650, 800);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();

        EditText editText = dialog.findViewById(R.id.itemStoneNameSearch);
        ListView listView = dialog.findViewById(R.id.searchableSpinnerList);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireActivity()
                        , R.layout.dropdown_list_item, gemStockItem.getVariants());

        listView.setAdapter(adapter);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                adapter.getFilter().filter(charSequence);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        listView.setOnItemClickListener((adapterView, view1, i, l) -> {
            fragmentBinding.itemStoneNameSearch.setText(adapter.getItem(i));
            dialog.dismiss();
        });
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
