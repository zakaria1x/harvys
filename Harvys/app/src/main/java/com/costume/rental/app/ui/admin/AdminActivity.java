package com.costume.rental.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.utils.SessionManager;
import com.costume.rental.app.viewmodel.CostumeViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class AdminActivity extends AppCompatActivity implements AdminCostumeAdapter.OnAdminActionListener {
    
    private FloatingActionButton fabAddCostume;
    private RecyclerView rvCostumes;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    
    private CostumeViewModel costumeViewModel;
    private AdminCostumeAdapter adapter;
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        
        // Check admin permissions
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, R.string.admin_only, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        costumeViewModel = new ViewModelProvider(this).get(CostumeViewModel.class);
        
        initViews();
        setupRecyclerView();
        setupClickListeners();
        setupSwipeRefresh();
        observeViewModel();
        
        // Load costumes
        costumeViewModel.fetchCostumes();
    }
    
    private void initViews() {
        fabAddCostume = findViewById(R.id.fab_add_costume);
        rvCostumes = findViewById(R.id.rv_costumes);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
    }
    
    private void setupRecyclerView() {
        adapter = new AdminCostumeAdapter(this);
        rvCostumes.setLayoutManager(new LinearLayoutManager(this));
        rvCostumes.setAdapter(adapter);
    }
    
    private void setupClickListeners() {
        fabAddCostume.setOnClickListener(v -> showAddCostumeDialog());
    }
    
    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.gold, R.color.dark_blue);
        swipeRefresh.setOnRefreshListener(() -> costumeViewModel.fetchCostumes());
    }
    
    private void observeViewModel() {
        costumeViewModel.getCostumes().observe(this, costumes -> {
            if (costumes != null) {
                adapter.setCostumes(costumes);
            }
        });
        
        costumeViewModel.getIsLoading().observe(this, isLoading -> {
            if (swipeRefresh.isRefreshing()) {
                swipeRefresh.setRefreshing(isLoading);
            } else {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
    }
    
    @Override
    public void onDeleteCostume(Costume costume) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_costume)
                .setMessage(R.string.delete_confirmation)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    costumeViewModel.deleteCostume(costume.getId()).observe(this, response -> {
                        if (response.isSuccess()) {
                            Toast.makeText(this, "Costume supprimé", Toast.LENGTH_SHORT).show();
                            costumeViewModel.fetchCostumes(); // Refresh list
                        } else {
                            Snackbar.make(findViewById(android.R.id.content), 
                                "Erreur: " + response.getMessage(), 
                                Snackbar.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
    
    private void showAddCostumeDialog() {
        AddCostumeDialogFragment dialog = new AddCostumeDialogFragment();
        dialog.setOnCostumeAddedListener(() -> {
            costumeViewModel.fetchCostumes();
            Toast.makeText(this, "Costume ajouté", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getSupportFragmentManager(), "add_costume");
    }
}
