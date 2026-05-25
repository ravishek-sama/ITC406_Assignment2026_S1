package com.example.blooddonationapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DonationHistoryAdapter extends RecyclerView.Adapter<DonationHistoryAdapter.HistoryViewHolder> {

    private List<DonationHistory> historyList;

    public DonationHistoryAdapter(List<DonationHistory> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donation_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        DonationHistory history = historyList.get(position);
        holder.tvHistoryHospital.setText(history.getHospitalName());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        holder.tvHistoryDate.setText("Date: " + sdf.format(new Date(history.getDate())));
        
        holder.tvHistoryUnits.setText("Units: " + history.getUnits());
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistoryHospital, tvHistoryDate, tvHistoryUnits;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryHospital = itemView.findViewById(R.id.tvHistoryHospital);
            tvHistoryDate = itemView.findViewById(R.id.tvHistoryDate);
            tvHistoryUnits = itemView.findViewById(R.id.tvHistoryUnits);
        }
    }
}
