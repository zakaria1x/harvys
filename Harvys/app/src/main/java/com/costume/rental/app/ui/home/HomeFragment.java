package com.costume.rental.app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.ui.detail.CostumeDetailActivity;
import com.costume.rental.app.viewmodel.CostumeViewModel;

public class HomeFragment extends Fragment {
    
    private SearchView searchView;
    private RecyclerView rvCostumes;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View emptyState;
    
    private CostumeViewModel costumeViewModel;
    private CostumeAdapter costumeAdapter;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        // Initialize ViewModel
        costumeViewModel = new ViewModelProvider(this).get(CostumeViewModel.class);
        
        initViews(view);
        setupRecyclerView();
        setupSearchView();
        setupSwipeRefresh();
        observeViewModel();
        
        // Fetch costumes initially
        costumeViewModel.fetchCostumes();
        
        return view;
    }
    
    private void initViews(View view) {
        searchView = view.findViewById(R.id.search_view);
        rvCostumes = view.findViewById(R.id.rv_costumes);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        emptyState = view.findViewById(R.id.empty_state);
    }
    
    private void setupRecyclerView() {
        costumeAdapter = new CostumeAdapter(this::onCostumeClicked);
        rvCostumes.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvCostumes.setAdapter(costumeAdapter);
    }
    
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                costumeViewModel.filterCostumes(newText);
                return true;
            }
        });
    }
    
    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.gold, R.color.dark_blue);
        swipeRefresh.setOnRefreshListener(() -> costumeViewModel.fetchCostumes());
    }
    
    private void observeViewModel() {
        // Observe filtered costumes
        costumeViewModel.getFilteredCostumes().observe(getViewLifecycleOwner(), costumes -> {
            costumeAdapter.setCostumes(costumes);
            
            // Show/hide empty state
            if (costumes == null || costumes.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                rvCostumes.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                rvCostumes.setVisibility(View.VISIBLE);
            }
        });
        
        // Observe loading state
        costumeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefresh.isRefreshing()) {
                swipeRefresh.setRefreshing(isLoading);
            } else {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
    }
    
    private void onCostumeClicked(Costume costume) {
        Intent intent = new Intent(requireContext(), CostumeDetailActivity.class);
        intent.putExtra("costume", costume);
        startActivity(intent);
    }
}
