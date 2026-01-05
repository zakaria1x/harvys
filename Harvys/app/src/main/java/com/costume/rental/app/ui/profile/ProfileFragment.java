package com.costume.rental.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.costume.rental.app.R;
import com.costume.rental.app.ui.admin.AdminActivity;
import com.costume.rental.app.ui.auth.LoginActivity;
import com.costume.rental.app.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileFragment extends Fragment {
    
    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvAdminBadge;
    private MaterialButton btnAdminPanel;
    private MaterialButton btnLogout;
    
    private SessionManager sessionManager;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        sessionManager = new SessionManager(requireContext());
        
        initViews(view);
        displayUserInfo();
        setupClickListeners();
        
        return view;
    }
    
    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserEmail = view.findViewById(R.id.tv_user_email);
        tvAdminBadge = view.findViewById(R.id.tv_admin_badge);
        btnAdminPanel = view.findViewById(R.id.btn_admin_panel);
        btnLogout = view.findViewById(R.id.btn_logout);
    }
    
    private void displayUserInfo() {
        tvUserName.setText(sessionManager.getUserName());
        tvUserEmail.setText(sessionManager.getUserEmail());
        
        // Show admin features if user is admin
        if (sessionManager.isAdmin()) {
            tvAdminBadge.setVisibility(View.VISIBLE);
            btnAdminPanel.setVisibility(View.VISIBLE);
        } else {
            tvAdminBadge.setVisibility(View.GONE);
            btnAdminPanel.setVisibility(View.GONE);
        }
    }
    
    private void setupClickListeners() {
        btnAdminPanel.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AdminActivity.class);
            startActivity(intent);
        });
        
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }
    
    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Déconnexion")
                .setMessage("Êtes-vous sûr de vouloir vous déconnecter ?")
                .setPositiveButton(R.string.yes, (dialog, which) -> logout())
                .setNegativeButton(R.string.no, null)
                .show();
    }
    
    private void logout() {
        sessionManager.clearSession();
        
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
