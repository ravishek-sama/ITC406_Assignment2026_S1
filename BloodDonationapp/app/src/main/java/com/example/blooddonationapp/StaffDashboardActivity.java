package com.example.blooddonationapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class StaffDashboardActivity extends AppCompatActivity {

    private Spinner ddmBloodType;
    private DonorAdapter adapter;
    private List<Donor> donorList;
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        ddmBloodType = findViewById(R.id.ddmSearchBloodType);
        RecyclerView rvDonors = findViewById(R.id.rvDonors);
        Button btnCreateEmergency = findViewById(R.id.btnCreateEmergency);
        Button btnManageHospital = findViewById(R.id.btnManageHospital);
        Button btnCheckResponses = findViewById(R.id.btnCheckResponses);
        Button btnLogout = findViewById(R.id.btnStaffLogout);

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(StaffDashboardActivity.this, LoginActivity.class));
            finish();
        });

        donorList = new ArrayList<>();
        adapter = new DonorAdapter(donorList);
        rvDonors.setLayoutManager(new LinearLayoutManager(this));
        rvDonors.setAdapter(adapter);

        String[] bloodTypes = {"All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmBloodType.setAdapter(bloodAdapter);

        ddmBloodType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadDonors(bloodTypes[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnCreateEmergency.setOnClickListener(v -> startActivity(new Intent(StaffDashboardActivity.this, EmergencyRequestActivity.class)));
        btnManageHospital.setOnClickListener(v -> startActivity(new Intent(StaffDashboardActivity.this, HospitalDetailActivity.class)));
        btnCheckResponses.setOnClickListener(v -> startActivity(new Intent(StaffDashboardActivity.this, StaffResponsesActivity.class)));
    }

    private void loadDonors(String bloodType) {
        Query query = mFirestore.collection("Donors");
        if (!"All".equals(bloodType)) {
            query = query.whereEqualTo("bloodType", bloodType);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            donorList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                Donor donor = doc.toObject(Donor.class);
                if (donor != null) {
                    donorList.add(donor);
                }
            }
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> {
            Toast.makeText(StaffDashboardActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
