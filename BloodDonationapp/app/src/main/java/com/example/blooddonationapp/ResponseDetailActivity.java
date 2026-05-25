package com.example.blooddonationapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ResponseDetailActivity extends AppCompatActivity {

    private DonorResponseAdapter adapter;
    private List<Map<String, Object>> responseList;
    private FirebaseFirestore mFirestore;
    private String requestId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_response_detail);

        mFirestore = FirebaseFirestore.getInstance();
        requestId = getIntent().getStringExtra("requestId");

        RecyclerView rvResponses = findViewById(R.id.rvDonorResponses);
        Button btnBack = findViewById(R.id.btnBackFromDetails);
        Button btnDelete = findViewById(R.id.btnDeleteRequest);

        responseList = new ArrayList<>();
        adapter = new DonorResponseAdapter(responseList);
        rvResponses.setLayoutManager(new LinearLayoutManager(this));
        rvResponses.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> deleteEmergencyRequest());

        if (requestId != null) {
            loadDonorResponses();
        }
    }

    private void deleteEmergencyRequest() {
        if (requestId == null) return;

        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Request")
                .setMessage("Are you sure you want to delete this emergency broadcast?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    mFirestore.collection("EmergencyRequests").document(requestId).delete()
                            .addOnSuccessListener(aVoid -> {
                                mFirestore.collection("DonorResponses")
                                        .whereEqualTo("requestId", requestId)
                                        .get()
                                        .addOnSuccessListener(queryDocumentSnapshots -> {
                                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                                doc.getReference().delete();
                                            }
                                            Toast.makeText(this, "Request Deleted", Toast.LENGTH_SHORT).show();
                                            finish();
                                        });
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Error deleting request", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void loadDonorResponses() {
        mFirestore.collection("DonorResponses")
                .whereEqualTo("requestId", requestId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    responseList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        responseList.add(doc.getData());
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
