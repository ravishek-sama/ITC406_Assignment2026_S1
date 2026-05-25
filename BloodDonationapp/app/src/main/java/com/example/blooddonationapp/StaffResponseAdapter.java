package com.example.blooddonationapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StaffResponseAdapter extends RecyclerView.Adapter<StaffResponseAdapter.ResponseViewHolder> {

    private List<EmergencyRequest> requestList;

    public StaffResponseAdapter(List<EmergencyRequest> requestList) {
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public ResponseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_emergency_request, parent, false);
        return new ResponseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResponseViewHolder holder, int position) {
        EmergencyRequest request = requestList.get(position);
        holder.txtHospital.setText(request.getHospitalName());
        holder.txtBloodType.setText("Requested Type: " + request.getBloodType());
        holder.txtDetails.setText(request.getDetails());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        holder.txtDate.setText("Sent on: " + sdf.format(new Date(request.getTimestamp())));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ResponseDetailActivity.class);
            intent.putExtra("requestId", request.getRequestId());
            intent.putExtra("requestedBloodType", request.getBloodType());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class ResponseViewHolder extends RecyclerView.ViewHolder {
        TextView txtHospital, txtBloodType, txtDetails, txtDate;

        public ResponseViewHolder(@NonNull View itemView) {
            super(itemView);
            txtHospital = itemView.findViewById(R.id.txtReqHospital);
            txtBloodType = itemView.findViewById(R.id.txtReqBloodType);
            txtDetails = itemView.findViewById(R.id.txtReqDetails);
            txtDate = itemView.findViewById(R.id.txtReqDate);
        }
    }
}
