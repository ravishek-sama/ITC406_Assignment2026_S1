package com.example.blooddonationapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;

public class DonorResponseAdapter extends RecyclerView.Adapter<DonorResponseAdapter.DonorViewHolder> {

    private List<Map<String, Object>> responseList;

    public DonorResponseAdapter(List<Map<String, Object>> responseList) {
        this.responseList = responseList;
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donor, parent, false);
        return new DonorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Map<String, Object> response = responseList.get(position);
        holder.txtDonorName.setText((String) response.get("donorName"));
        holder.txtBloodType.setText("Blood Type: " + response.get("donorBloodType"));
        
        String phone = (String) response.get("donorPhone");
        holder.txtContact.setText("Phone: " + (phone != null ? phone : "N/A"));
    }

    @Override
    public int getItemCount() {
        return responseList.size();
    }

    public static class DonorViewHolder extends RecyclerView.ViewHolder {
        TextView txtDonorName, txtBloodType, txtContact;

        public DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDonorName = itemView.findViewById(R.id.txtDonorName);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtContact = itemView.findViewById(R.id.txtContact);
        }
    }
}
