package com.costume.rental.app.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class CostumeAdapter extends RecyclerView.Adapter<CostumeAdapter.CostumeViewHolder> {
    
    private List<Costume> costumes = new ArrayList<>();
    private OnCostumeClickListener listener;
    
    public interface OnCostumeClickListener {
        void onCostumeClick(Costume costume);
    }
    
    public CostumeAdapter(OnCostumeClickListener listener) {
        this.listener = listener;
    }
    
    public void setCostumes(List<Costume> costumes) {
        this.costumes = costumes != null ? costumes : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public CostumeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_costume, parent, false);
        return new CostumeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CostumeViewHolder holder, int position) {
        Costume costume = costumes.get(position);
        holder.bind(costume);
    }
    
    @Override
    public int getItemCount() {
        return costumes.size();
    }
    
    class CostumeViewHolder extends RecyclerView.ViewHolder {
        
        private ImageView ivCostumeImage;
        private TextView tvCostumeName;
        private TextView tvCategory;
        private TextView tvPrice;
        private TextView tvAvailability;
        
        public CostumeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCostumeImage = itemView.findViewById(R.id.iv_costume_image);
            tvCostumeName = itemView.findViewById(R.id.tv_costume_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvAvailability = itemView.findViewById(R.id.tv_availability);
        }
        
        public void bind(Costume costume) {
            tvCostumeName.setText(costume.getName());
            tvCategory.setText(costume.getCategory());
            tvPrice.setText(String.format(Locale.FRANCE, "%.0f€%s", 
                costume.getPricePerDay(), 
                itemView.getContext().getString(R.string.per_day)));
            
            // Set availability
            if (costume.isAvailable()) {
                tvAvailability.setText(R.string.available);
                tvAvailability.setBackgroundColor(itemView.getContext().getColor(R.color.success));
                tvAvailability.setVisibility(View.VISIBLE);
            } else {
                tvAvailability.setText(R.string.unavailable);
                tvAvailability.setBackgroundColor(itemView.getContext().getColor(R.color.error));
                tvAvailability.setVisibility(View.VISIBLE);
            }
            
            // Load image with Glide
            Glide.with(itemView.getContext())
                    .load(costume.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(ivCostumeImage);
            
            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCostumeClick(costume);
                }
            });
        }
    }
}
