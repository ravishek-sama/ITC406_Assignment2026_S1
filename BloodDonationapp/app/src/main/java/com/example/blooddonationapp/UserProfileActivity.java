package com.example.blooddonationapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class UserProfileActivity extends AppCompatActivity {

    private TextView txtName, txtBloodType, txtEmail;
    private EmergencyRequestAdapter adapter;
    private List<EmergencyRequest> requestList;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        txtName = findViewById(R.id.txtProfileName);
        txtBloodType = findViewById(R.id.txtProfileBloodType);
        txtEmail = findViewById(R.id.txtProfileEmail);
        RecyclerView rvRequests = findViewById(R.id.rvBloodRequests);
        Button btnLogout = findViewById(R.id.btnLogout);

        requestList = new ArrayList<>();
        adapter = new EmergencyRequestAdapter(requestList);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(UserProfileActivity.this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            startActivity(new Intent(UserProfileActivity.this, EditProfileActivity.class));
        });

        findViewById(R.id.btnBackToDashboard).setOnClickListener(v -> finish());

        loadUserProfile();
        loadEmergencyRequests();
    }

    private void loadUserProfile() {
        if (mAuth.getCurrentUser() == null) return;
        String userId = mAuth.getCurrentUser().getUid();
        mFirestore.collection("Donors").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Donor donor = documentSnapshot.toObject(Donor.class);
                        if (donor != null) {
                            txtName.setText(donor.getFullName());
                            txtBloodType.setText("Blood Type: " + donor.getBloodType());
                            txtEmail.setText(donor.getEmail());
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(UserProfileActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadEmergencyRequests() {
        mFirestore.collection("EmergencyRequests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(UserProfileActivity.this, "Error loading requests", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        requestList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            EmergencyRequest request = doc.toObject(EmergencyRequest.class);
                            if (request != null) {
                                request.setRequestId(doc.getId());
                                requestList.add(request);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
