package com.costume.rental.app.ui.admin;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.viewmodel.CostumeViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddCostumeDialogFragment extends DialogFragment {
    
    private TextInputLayout tilName, tilDescription, tilCategory, tilSize, tilPrice, tilImageUrl;
    private TextInputEditText etName, etDescription, etCategory, etSize, etPrice, etImageUrl;
    private CheckBox cbAvailable;
    
    private CostumeViewModel costumeViewModel;
    private OnCostumeAddedListener listener;
    
    public interface OnCostumeAddedListener {
        void onCostumeAdded();
    }
    
    public void setOnCostumeAddedListener(OnCostumeAddedListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_costume, null);
        
        costumeViewModel = new ViewModelProvider(requireActivity()).get(CostumeViewModel.class);
        
        initViews(view);
        
        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_costume)
                .setView(view)
                .setPositiveButton(R.string.save, (dialog, which) -> addCostume())
                .setNegativeButton(R.string.cancel, null)
                .create();
    }
    
    private void initViews(View view) {
        tilName = view.findViewById(R.id.til_name);
        tilDescription = view.findViewById(R.id.til_description);
        tilCategory = view.findViewById(R.id.til_category);
        tilSize = view.findViewById(R.id.til_size);
        tilPrice = view.findViewById(R.id.til_price);
        tilImageUrl = view.findViewById(R.id.til_image_url);
        
        etName = view.findViewById(R.id.et_name);
        etDescription = view.findViewById(R.id.et_description);
        etCategory = view.findViewById(R.id.et_category);
        etSize = view.findViewById(R.id.et_size);
        etPrice = view.findViewById(R.id.et_price);
        etImageUrl = view.findViewById(R.id.et_image_url);
        
        cbAvailable = view.findViewById(R.id.cb_available);
    }
    
    private void addCostume() {
        // Get values
        String name = etName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String size = etSize.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        boolean isAvailable = cbAvailable.isChecked();
        
        // Basic validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr)) {
            return;
        }
        
        double price = Double.parseDouble(priceStr);
        
        // Create costume object
        Costume costume = new Costume(null, name, description, category, size, price, imageUrl, isAvailable);
        
        // Submit to backend
        costumeViewModel.createCostume(costume).observe(this, response -> {
            if (response.isSuccess() && listener != null) {
                listener.onCostumeAdded();
            }
        });
    }
}
