package com.costume.rental.app.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.ui.rental.RentalActivity;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class CostumeDetailActivity extends AppCompatActivity {
    
    private ImageView ivCostumeImage;
    private TextView tvCostumeName;
    private TextView tvCategory;
    private TextView tvSize;
    private TextView tvPrice;
    private TextView tvDescription;
    private TextView tvAvailability;
    private MaterialButton btnRent;
    
    private Costume costume;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_costume_detail);
        
        // Get costume from intent
        costume = getIntent().getParcelableExtra("costume");
        if (costume == null) {
            finish();
            return;
        }
        
        initViews();
        displayCostumeDetails();
        setupClickListeners();
    }
    
    private void initViews() {
        ivCostumeImage = findViewById(R.id.iv_costume_image);
        tvCostumeName = findViewById(R.id.tv_costume_name);
        tvCategory = findViewById(R.id.tv_category);
        tvSize = findViewById(R.id.tv_size);
        tvPrice = findViewById(R.id.tv_price);
        tvDescription = findViewById(R.id.tv_description);
        tvAvailability = findViewById(R.id.tv_availability);
        btnRent = findViewById(R.id.btn_rent);
    }
    
    private void displayCostumeDetails() {
        tvCostumeName.setText(costume.getName());
        tvCategory.setText(String.format("%s: %s", getString(R.string.category), costume.getCategory()));
        tvSize.setText(String.format("%s: %s", getString(R.string.size), costume.getSize()));
        tvPrice.setText(String.format(Locale.FRANCE, "%.0f€%s", 
            costume.getPricePerDay(), 
            getString(R.string.per_day)));
        tvDescription.setText(costume.getDescription());
        
        // Set availability
        if (costume.isAvailable()) {
            tvAvailability.setText(R.string.available);
            tvAvailability.setBackgroundColor(getColor(R.color.success));
            btnRent.setEnabled(true);
        } else {
            tvAvailability.setText(R.string.unavailable);
            tvAvailability.setBackgroundColor(getColor(R.color.error));
            btnRent.setEnabled(false);
            btnRent.setText(R.string.not_available_for_rent);
        }
        
        // Load image
        Glide.with(this)
                .load(costume.getImageUrl())
                .placeholder(R.color.gray_light)
                .error(R.color.gray_medium)
                .centerCrop()
                .into(ivCostumeImage);
    }
    
    private void setupClickListeners() {
        btnRent.setOnClickListener(v -> {
            Intent intent = new Intent(CostumeDetailActivity.this, RentalActivity.class);
            intent.putExtra("costume", costume);
            startActivity(intent);
        });
    }
}
