package com.costume.rental.app.ui.rental;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.model.Rental;
import com.costume.rental.app.viewmodel.RentalViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RentalActivity extends AppCompatActivity {
    
    private ImageView ivCostumeImage;
    private TextView tvCostumeName;
    private TextView tvCostumePrice;
    private TextInputLayout tilStartDate, tilNumberOfDays;
    private TextInputEditText etStartDate, etNumberOfDays;
    private TextView tvTotalPrice;
    private MaterialButton btnSubmitRental;
    private ProgressBar progressBar;
    
    private RentalViewModel rentalViewModel;
    private Costume costume;
    private Calendar selectedDate;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rental);
        
        // Get costume from intent
        costume = getIntent().getParcelableExtra("costume");
        if (costume == null) {
            finish();
            return;
        }
        
        // Initialize ViewModel
        rentalViewModel = new ViewModelProvider(this).get(RentalViewModel.class);
        
        initViews();
        displayCostumeInfo();
        setupDatePicker();
        setupPriceCalculation();
        setupClickListeners();
        observeViewModel();
    }
    
    private void initViews() {
        ivCostumeImage = findViewById(R.id.iv_costume_image);
        tvCostumeName = findViewById(R.id.tv_costume_name);
        tvCostumePrice = findViewById(R.id.tv_costume_price);
        tilStartDate = findViewById(R.id.til_start_date);
        tilNumberOfDays = findViewById(R.id.til_number_of_days);
        etStartDate = findViewById(R.id.et_start_date);
        etNumberOfDays = findViewById(R.id.et_number_of_days);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        btnSubmitRental = findViewById(R.id.btn_submit_rental);
        progressBar = findViewById(R.id.progress_bar);
    }
    
    private void displayCostumeInfo() {
        tvCostumeName.setText(costume.getName());
        tvCostumePrice.setText(String.format(Locale.FRANCE, "%.0f€%s", 
            costume.getPricePerDay(), 
            getString(R.string.per_day)));
        
        Glide.with(this)
                .load(costume.getImageUrl())
                .placeholder(R.color.gray_light)
                .error(R.color.gray_medium)
                .centerCrop()
                .into(ivCostumeImage);
    }
    
    private void setupDatePicker() {
        selectedDate = Calendar.getInstance();
        
        etStartDate.setOnClickListener(v -> {
            // Use MaterialDatePicker for better Material3 theme support
            com.google.android.material.datepicker.MaterialDatePicker<Long> datePicker = 
                com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Sélectionner une date")
                    .setSelection(selectedDate.getTimeInMillis())
                    .build();
            
            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDate.setTimeInMillis(selection);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
                etStartDate.setText(sdf.format(selectedDate.getTime()));
                tilStartDate.setError(null); // Clear error when date is selected
                calculateTotalPrice();
            });
            
            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });
    }
    
    private void setupPriceCalculation() {
        etNumberOfDays.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotalPrice();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void calculateTotalPrice() {
        String daysStr = etNumberOfDays.getText().toString().trim();
        if (!TextUtils.isEmpty(daysStr)) {
            try {
                int days = Integer.parseInt(daysStr);
                if (days > 0) {
                    double total = costume.getPricePerDay() * days;
                    tvTotalPrice.setText(String.format(Locale.FRANCE, "%.0f€", total));
                } else {
                    tvTotalPrice.setText("0€");
                }
            } catch (NumberFormatException e) {
                tvTotalPrice.setText("0€");
            }
        } else {
            tvTotalPrice.setText("0€");
        }
    }
    
    private void setupClickListeners() {
        btnSubmitRental.setOnClickListener(v -> submitRental());
    }
    
    private void observeViewModel() {
        rentalViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnSubmitRental.setEnabled(!isLoading);
        });
    }
    
    private void submitRental() {
        // Clear errors
        tilStartDate.setError(null);
        tilNumberOfDays.setError(null);
        
        // Get values
        String startDate = etStartDate.getText().toString().trim();
        String daysStr = etNumberOfDays.getText().toString().trim();
        
        // Validation
        boolean isValid = true;
        
        if (TextUtils.isEmpty(startDate)) {
            tilStartDate.setError("Date requise");
            isValid = false;
        }
        
        if (TextUtils.isEmpty(daysStr)) {
            tilNumberOfDays.setError("Nombre de jours requis");
            isValid = false;
        }
        
        if (!isValid) return;
        
        int numberOfDays = Integer.parseInt(daysStr);
        if (numberOfDays <= 0) {
            tilNumberOfDays.setError("Doit être supérieur à 0");
            return;
        }
        
        // Convert date to API format (yyyy-MM-dd)
        SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);
        String formattedDate = apiFormat.format(selectedDate.getTime());
        
        // Create rental object
        Rental rental = new Rental(costume.getId(), formattedDate, numberOfDays);
        
        // Submit rental
        rentalViewModel.createRental(rental).observe(this, response -> {
            if (response.isSuccess()) {
                Toast.makeText(this, getString(R.string.rental_success), Toast.LENGTH_LONG).show();
                finish();
            } else {
                String errorMessage = response.getMessage() != null ? 
                    response.getMessage() : getString(R.string.rental_error);
                Snackbar.make(findViewById(android.R.id.content), errorMessage, Snackbar.LENGTH_LONG).show();
            }
        });
    }
}
