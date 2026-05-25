package com.example.blooddonationapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class StaffResponsesActivity extends AppCompatActivity {

    private StaffResponseAdapter adapter;
    private List<EmergencyRequest> requestList;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_responses);

        mFirestore = FirebaseFirestore.getInstance();

        RecyclerView rvRequests = findViewById(R.id.rvStaffRequests);
        Button btnBack = findViewById(R.id.btnBackFromResponses);

        requestList = new ArrayList<>();
        adapter = new StaffResponseAdapter(requestList);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        loadRecentRequests();
    }

    private void loadRecentRequests() {
        mFirestore.collection("EmergencyRequests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    requestList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        EmergencyRequest request = doc.toObject(EmergencyRequest.class);
                        if (request != null) {
                            request.setRequestId(doc.getId());
                            requestList.add(request);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
