package com.costume.rental.app.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.costume.rental.app.R;
import com.costume.rental.app.model.Costume;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminCostumeAdapter extends RecyclerView.Adapter<AdminCostumeAdapter.AdminCostumeViewHolder> {
    
    private List<Costume> costumes = new ArrayList<>();
    private OnAdminActionListener listener;
    
    public interface OnAdminActionListener {
        void onDeleteCostume(Costume costume);
    }
    
    public AdminCostumeAdapter(OnAdminActionListener listener) {
        this.listener = listener;
    }
    
    public void setCostumes(List<Costume> costumes) {
        this.costumes = costumes != null ? costumes : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public AdminCostumeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_costume, parent, false);
        return new AdminCostumeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AdminCostumeViewHolder holder, int position) {
        Costume costume = costumes.get(position);
        holder.bind(costume);
    }
    
    @Override
    public int getItemCount() {
        return costumes.size();
    }
    
    class AdminCostumeViewHolder extends RecyclerView.ViewHolder {
        
        private ImageView ivCostumeImage;
        private TextView tvCostumeName;
        private TextView tvCategory;
        private TextView tvPrice;
        private ImageButton btnDelete;
        
        public AdminCostumeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCostumeImage = itemView.findViewById(R.id.iv_costume_image);
            tvCostumeName = itemView.findViewById(R.id.tv_costume_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvPrice = itemView.findViewById(R.id.tv_price);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
        
        public void bind(Costume costume) {
            tvCostumeName.setText(costume.getName());
            tvCategory.setText(String.format("%s: %s", 
                itemView.getContext().getString(R.string.category), 
                costume.getCategory()));
            tvPrice.setText(String.format(Locale.FRANCE, "%.0f€ / jour", costume.getPricePerDay()));
            
            Glide.with(itemView.getContext())
                    .load(costume.getImageUrl())
                    .placeholder(R.color.gray_light)
                    .error(R.color.gray_medium)
                    .centerCrop()
                    .into(ivCostumeImage);
            
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteCostume(costume);
                }
            });
        }
    }
}
