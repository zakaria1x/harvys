package com.costume.rental.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.repository.CostumeRepository;

import java.util.ArrayList;
import java.util.List;

public class CostumeViewModel extends AndroidViewModel {
    
    private final CostumeRepository costumeRepository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<List<Costume>> costumesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Costume>> filteredCostumesLiveData = new MutableLiveData<>();
    
    public CostumeViewModel(@NonNull Application application) {
        super(application);
        costumeRepository = new CostumeRepository(application);
    }
    
    /**
     * Fetch all costumes from backend
     */
    public void fetchCostumes() {
        isLoading.setValue(true);
        costumeRepository.getCostumes().observeForever(response -> {
            isLoading.setValue(false);
            if (response.isSuccess() && response.getData() != null) {
                costumesLiveData.setValue(response.getData());
                filteredCostumesLiveData.setValue(response.getData());
            }
        });
    }
    
    /**
     * Filter costumes by search query
     */
    public void filterCostumes(String query) {
        List<Costume> allCostumes = costumesLiveData.getValue();
        if (allCostumes == null || allCostumes.isEmpty()) {
            filteredCostumesLiveData.setValue(new ArrayList<>());
            return;
        }
        
        if (query == null || query.trim().isEmpty()) {
            filteredCostumesLiveData.setValue(allCostumes);
            return;
        }
        
        String lowerCaseQuery = query.toLowerCase().trim();
        List<Costume> filtered = new ArrayList<>();
        
        for (Costume costume : allCostumes) {
            if (costume.getName().toLowerCase().contains(lowerCaseQuery) ||
                costume.getCategory().toLowerCase().contains(lowerCaseQuery) ||
                costume.getDescription().toLowerCase().contains(lowerCaseQuery)) {
                filtered.add(costume);
            }
        }
        
        filteredCostumesLiveData.setValue(filtered);
    }
    
    /**
     * Create new costume (Admin only)
     */
    public LiveData<ApiResponse<Costume>> createCostume(Costume costume) {
        isLoading.setValue(true);
        LiveData<ApiResponse<Costume>> result = costumeRepository.createCostume(costume);
        result.observeForever(response -> isLoading.setValue(false));
        return result;
    }
    
    /**
     * Update costume (Admin only)
     */
    public LiveData<ApiResponse<Costume>> updateCostume(String id, Costume costume) {
        isLoading.setValue(true);
        LiveData<ApiResponse<Costume>> result = costumeRepository.updateCostume(id, costume);
        result.observeForever(response -> isLoading.setValue(false));
        return result;
    }
    
    /**
     * Delete costume (Admin only)
     */
    public LiveData<ApiResponse<Void>> deleteCostume(String id) {
        isLoading.setValue(true);
        LiveData<ApiResponse<Void>> result = costumeRepository.deleteCostume(id);
        result.observeForever(response -> isLoading.setValue(false));
        return result;
    }
    
    public LiveData<List<Costume>> getCostumes() {
        return costumesLiveData;
    }
    
    public LiveData<List<Costume>> getFilteredCostumes() {
        return filteredCostumesLiveData;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
}
