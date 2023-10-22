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
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.databinding.FragmentAddProductItemBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddProductItemFragment extends Fragment {

    public static final String TAG = AddProductItemFragment.class.getSimpleName();
    private FragmentAddProductItemBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private String productCategoryName;
    private int productCategoryId;
    private boolean createNewProduct;
    private ProductItem editProductItem;

    public static AddProductItemFragment newInstance() {
        return new AddProductItemFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding =
                DataBindingUtil.inflate(inflater, R.layout.fragment_add_product_item,
                        container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        if (getArguments() != null) {
            productCategoryName = getArguments().getString("PRODUCT.CATEGORY", "");
            editProductItem = getArguments().getParcelable("PRODUCT.ITEM");
            createNewProduct = getArguments()
                    .getBoolean("PRODUCT.CREATE.NEW.PRODUCT", true);
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        getProductCategoryId();
        setHeaderTitle();

        if (!createNewProduct && editProductItem != null) setProductItemData();

        fragmentBinding.newProductButton.setOnClickListener(v -> {
            addNewProductForm();
            fragmentBinding.productsScrollView.postDelayed(() ->
                    fragmentBinding.productsScrollView.fullScroll(View.FOCUS_DOWN), 100);
        });

        fragmentBinding.finishProcessButton.setOnClickListener(v -> {
            if (productCategoryName != null && !productCategoryName.isEmpty()) {
                Log.d(TAG, getProductItem().toString());
                if (createNewProduct) {
                    daoViewModel.insertProductItem(getProductItem());
                    getParentFragmentManager().popBackStack();
                } else {
                    daoViewModel.updateProductItem(getProductItem());
                    getParentFragmentManager().popBackStack();
                }
            } else {
                getParentFragmentManager().popBackStack();
                Log.d(TAG, "Error Occurred : Empty category name !");
            }
        });
    }

    private void setProductItemData (){
        if (!editProductItem.getProductItemTypes().isEmpty()) {
            setProductList(editProductItem.getProductItemTypes());
        }
    }

    private void setProductList (List<String> productList){
        final View unneccesaryView = fragmentBinding.productsFormList.getChildAt(0);
        fragmentBinding.productsFormList.removeView(unneccesaryView);
        for (String productName : productList) {
            updateProductForm(productName);
        }
    }

    private void getProductCategoryId (){
        if (productCategoryName != null && !productCategoryName.isEmpty()) {
            daoViewModel.getStockItemsBasedOnName(productCategoryName).
                    observe(getViewLifecycleOwner(), stockItems -> {
                if (!stockItems.isEmpty()) {
                    productCategoryId = stockItems.get(0).getId();
                } else {
                    Log.d(TAG, "Error Occurred : No products found !");
                }
            });
        } else {
            Log.d(TAG, "Error Occurred : Empty category name !");
        }
    }

    private void setHeaderTitle (){
        if (productCategoryName != null && !productCategoryName.isEmpty()) {
            if (!createNewProduct && editProductItem != null) {
                fragmentBinding.headerTitle.
                        setText(String.format(getString(R.string.update_item_fragment_header_text),
                                productCategoryName));
            } else {
                fragmentBinding.headerTitle.
                        setText(String.format(getString(R.string.add_product_item_fragment_header_text),
                                productCategoryName));
            }
        } else {
            fragmentBinding.headerTitle.setText(R.string.fragment_add_product_no_category_warning_text);
        }
    }

    private void addNewProductForm (){
        final View productView = View.
                inflate(requireActivity(), R.layout.add_product_item, null);

        RelativeLayout.LayoutParams layoutParams =
                new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) requireActivity().getResources().getDimension(R.dimen.margin_small);
        layoutParams.setMargins(0, margin, 0, margin);
        productView.setLayoutParams(layoutParams);
        LinearLayout formCloseButton = productView.findViewById(R.id.formCloseButton);
        formCloseButton.setVisibility(View.VISIBLE);
        formCloseButton.setOnClickListener(v -> removeProductForm(productView));

        fragmentBinding.productsFormList.addView(productView);
    }

    private void updateProductForm (String productName){
        final View productView = View.
                inflate(requireActivity(), R.layout.add_product_item, null);

        RelativeLayout.LayoutParams layoutParams =
                new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) requireActivity().getResources().getDimension(R.dimen.margin_small);
        layoutParams.setMargins(0, margin, 0, margin);
        productView.setLayoutParams(layoutParams);
        LinearLayout formCloseButton = productView.findViewById(R.id.formCloseButton);
        EditText editText = productView.findViewById(R.id.productNameEditText);
        formCloseButton.setVisibility(View.VISIBLE);
        formCloseButton.setOnClickListener(v -> removeProductForm(productView));
        editText.setText(productName);

        fragmentBinding.productsFormList.addView(productView);
    }
    private void removeProductForm (View view){
        fragmentBinding.productsFormList.removeView(view);
    }

    private ProductItem getProductItem (){
        ProductItem productItem =
                new ProductItem(productCategoryId, productCategoryName, getProductList());

        if (!createNewProduct && editProductItem != null) productItem.setId(editProductItem.getId());

        return productItem;
    }

    private List<String> getProductList (){
        List<String> productList = new ArrayList<>();
        LinearLayout productFormList = fragmentBinding.productsFormList;
        for (int parentItemCount = 0;
             parentItemCount < productFormList.getChildCount(); parentItemCount++) {
            if (productFormList.getChildAt(parentItemCount) instanceof RelativeLayout) {
                RelativeLayout parentLayout =
                        (RelativeLayout) productFormList.getChildAt(parentItemCount);
                for (int childItemCount = 0;
                     childItemCount < parentLayout.getChildCount(); childItemCount++) {
                    if (parentLayout.getChildAt(childItemCount) instanceof EditText) {
                        EditText editText = (EditText) parentLayout.getChildAt(childItemCount);
                        if (!editText.getText().toString().isEmpty()) {
                            productList.add(editText.getText().toString());
                        }
                    }
                }
            }
        }
        return productList;
    }

}
