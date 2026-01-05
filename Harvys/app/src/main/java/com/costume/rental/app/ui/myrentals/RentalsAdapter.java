package com.costume.rental.app.ui.myrentals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.costume.rental.app.R;
import com.costume.rental.app.model.Rental;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RentalsAdapter extends RecyclerView.Adapter<RentalsAdapter.RentalViewHolder> {
    
    private List<Rental> rentals = new ArrayList<>();
    
    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals != null ? rentals : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public RentalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rental, parent, false);
        return new RentalViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RentalViewHolder holder, int position) {
        Rental rental = rentals.get(position);
        holder.bind(rental);
    }
    
    @Override
    public int getItemCount() {
        return rentals.size();
    }
    
    static class RentalViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvCostumeName;
        private TextView tvRentalDates;
        private TextView tvTotalPrice;
        private TextView tvStatus;
        
        public RentalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCostumeName = itemView.findViewById(R.id.tv_costume_name);
            tvRentalDates = itemView.findViewById(R.id.tv_rental_dates);
            tvTotalPrice = itemView.findViewById(R.id.tv_total_price);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
        
        public void bind(Rental rental) {
            // Display costume name
            tvCostumeName.setText(rental.getCostumeName() != null ? 
                rental.getCostumeName() : "Costume");
            
            // Display rental dates and duration
            String datesText = String.format(Locale.FRANCE, "Du %s - %d jours", 
                rental.getStartDate(), 
                rental.getNumberOfDays());
            tvRentalDates.setText(datesText);
            
            // Display total price
            tvTotalPrice.setText(String.format(Locale.FRANCE, "%.0f€", rental.getTotalPrice()));
            
            // Display status
            String status = rental.getStatus();
            if ("returned".equalsIgnoreCase(status) || "retourné".equalsIgnoreCase(status)) {
                tvStatus.setText(itemView.getContext().getString(R.string.returned));
                tvStatus.setBackgroundColor(itemView.getContext().getColor(R.color.gray_medium));
            } else {
                tvStatus.setText(itemView.getContext().getString(R.string.rented));
                tvStatus.setBackgroundColor(itemView.getContext().getColor(R.color.success));
            }
        }
    }
}
