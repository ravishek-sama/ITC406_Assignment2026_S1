package com.example.blooddonationapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RequestDetailActivity extends AppCompatActivity {

    private TextView txtHospName, txtHospAddress, txtHospLocation, txtBloodType, txtDetails, txtContact;
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;
    private String requestId, requestedBloodType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_detail);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        requestId = getIntent().getStringExtra("requestId");

        txtHospName = findViewById(R.id.txtDetHospName);
        txtHospAddress = findViewById(R.id.txtDetHospAddress);
        txtHospLocation = findViewById(R.id.txtDetHospLocation);
        txtBloodType = findViewById(R.id.txtDetBloodType);
        txtDetails = findViewById(R.id.txtDetDetails);
        txtContact = findViewById(R.id.txtDetContact);
        Button btnAccept = findViewById(R.id.btnAcceptRequest);
        Button btnBack = findViewById(R.id.btnBackToDashboard);

        if (requestId != null) {
            loadRequestDetails();
        }

        btnAccept.setOnClickListener(v -> checkBloodTypeAndAccept());
        btnBack.setOnClickListener(v -> finish());
    }

    private void checkBloodTypeAndAccept() {
        if (mAuth.getCurrentUser() == null) return;
        String userId = mAuth.getCurrentUser().getUid();

        mFirestore.collection("Donors").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userBloodType = documentSnapshot.getString("bloodType");
                        if (userBloodType != null && userBloodType.equals(requestedBloodType)) {
                            saveResponse(userId, documentSnapshot.getString("fullName"), userBloodType);
                        } else {
                            showMismatchPopup();
                        }
                    }
                });
    }

    private void showMismatchPopup() {
        new AlertDialog.Builder(this)
                .setTitle("Blood Type Mismatch")
                .setMessage("Blood type mismatch unable to donate")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void saveResponse(String userId, String userName, String bloodType) {
        mFirestore.collection("Donors").document(userId).get()
                .addOnSuccessListener(donorDoc -> {
                    String phone = donorDoc.getString("phone");
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("requestId", requestId);
                    response.put("donorId", userId);
                    response.put("donorName", userName);
                    response.put("donorBloodType", bloodType);
                    response.put("donorPhone", phone != null ? phone : "Not provided");
                    response.put("timestamp", System.currentTimeMillis());

                    mFirestore.collection("DonorResponses").add(response)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "Thank you! The hospital has been notified.", Toast.LENGTH_LONG).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
    }

    private void loadRequestDetails() {
        mFirestore.collection("EmergencyRequests").document(requestId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        requestedBloodType = documentSnapshot.getString("bloodType");
                        txtHospName.setText(documentSnapshot.getString("hospitalName"));
                        txtHospAddress.setText("Address: " + documentSnapshot.getString("hospitalAddress"));
                        txtHospLocation.setText("Location: " + documentSnapshot.getString("hospitalLocation"));
                        txtBloodType.setText("Blood Type Required: " + requestedBloodType);
                        txtDetails.setText(documentSnapshot.getString("details"));
                        txtContact.setText(documentSnapshot.getString("emergencyContact"));
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(RequestDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
