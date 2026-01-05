package com.costume.rental.app.ui.myrentals;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.costume.rental.app.R;
import com.costume.rental.app.viewmodel.RentalViewModel;
import com.google.android.material.snackbar.Snackbar;

public class MyRentalsFragment extends Fragment {
    
    private RecyclerView rvRentals;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View emptyState;
    
    private RentalViewModel rentalViewModel;
    private RentalsAdapter rentalsAdapter;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_rentals, container, false);
        
        // Initialize ViewModel
        rentalViewModel = new ViewModelProvider(this).get(RentalViewModel.class);
        
        initViews(view);
        setupRecyclerView();
        setupSwipeRefresh();
        observeViewModel();
        
        // Fetch rentals initially
        fetchRentals();
        
        return view;
    }
    
    private void initViews(View view) {
        rvRentals = view.findViewById(R.id.rv_rentals);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        emptyState = view.findViewById(R.id.empty_state);
    }
    
    private void setupRecyclerView() {
        rentalsAdapter = new RentalsAdapter();
        rvRentals.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRentals.setAdapter(rentalsAdapter);
    }
    
    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.gold, R.color.dark_blue);
        swipeRefresh.setOnRefreshListener(this::fetchRentals);
    }
    
    private void observeViewModel() {
        rentalViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefresh.isRefreshing()) {
                swipeRefresh.setRefreshing(isLoading);
            } else {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
    }
    
    private void fetchRentals() {
        rentalViewModel.fetchRentals().observe(getViewLifecycleOwner(), response -> {
            if (response.isSuccess() && response.getData() != null) {
                rentalsAdapter.setRentals(response.getData());
                
                // Show/hide empty state
                if (response.getData().isEmpty()) {
                    emptyState.setVisibility(View.VISIBLE);
                    rvRentals.setVisibility(View.GONE);
                } else {
                    emptyState.setVisibility(View.GONE);
                    rvRentals.setVisibility(View.VISIBLE);
                }
            } else {
                emptyState.setVisibility(View.VISIBLE);
                rvRentals.setVisibility(View.GONE);
                
                String errorMessage = response.getMessage() != null ? 
                    response.getMessage() : "Erreur de chargement";
                Snackbar.make(requireView(), errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
