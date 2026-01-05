package com.costume.rental.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.Rental;
import com.costume.rental.app.repository.RentalRepository;

import java.util.List;

public class RentalViewModel extends AndroidViewModel {
    
    private final RentalRepository rentalRepository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    public RentalViewModel(@NonNull Application application) {
        super(application);
        rentalRepository = new RentalRepository(application);
    }
    
    /**
     * Fetch user's rentals
     */
    public LiveData<ApiResponse<List<Rental>>> fetchRentals() {
        isLoading.setValue(true);
        LiveData<ApiResponse<List<Rental>>> result = rentalRepository.getRentals();
        result.observeForever(response -> isLoading.setValue(false));
        return result;
    }
    
    /**
     * Create new rental
     */
    public LiveData<ApiResponse<Rental>> createRental(Rental rental) {
        isLoading.setValue(true);
        LiveData<ApiResponse<Rental>> result = rentalRepository.createRental(rental);
        result.observeForever(response -> isLoading.setValue(false));
        return result;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
}
