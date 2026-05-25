package com.example.blooddonationapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class HospitalDetailActivity extends AppCompatActivity {

    private EditText fldName, fldAddress, fldContact, fldLocation;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_detail);

        mFirestore = FirebaseFirestore.getInstance();

        fldName = findViewById(R.id.fldHospName);
        fldAddress = findViewById(R.id.fldHospAddress);
        fldContact = findViewById(R.id.fldHospContact);
        fldLocation = findViewById(R.id.fldHospLocationDetails);
        Button btnSave = findViewById(R.id.btnSaveHospital);
        Button btnClear = findViewById(R.id.btnClearHospital);
        Button btnBack = findViewById(R.id.btnBackToDashboard);

        btnSave.setOnClickListener(v -> saveHospitalDetails());
        btnBack.setOnClickListener(v -> finish());
        
        btnClear.setOnClickListener(v -> {
            fldName.setText("");
            fldAddress.setText("");
            fldContact.setText("");
            fldLocation.setText("");
        });
    }

    private void saveHospitalDetails() {
        String name = fldName.getText().toString().trim();
        String address = fldAddress.getText().toString().trim();
        String contact = fldContact.getText().toString().trim();
        String location = fldLocation.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(address) || TextUtils.isEmpty(contact)) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Hospital hospital = new Hospital(null, name, address, contact, location);
        mFirestore.collection("Hospitals").add(hospital)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("hospitalId", documentReference.getId());
                    Toast.makeText(HospitalDetailActivity.this, "Hospital Added Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(HospitalDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
