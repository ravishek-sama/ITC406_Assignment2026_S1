package com.example.blooddonationapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText fldName, fldPhone;
    private Spinner ddmBloodType;
    private Button btnSave, btnDelete;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    private String[] bloodTypes = {"Please select your blood type", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        fldName = findViewById(R.id.fldEditName);
        fldPhone = findViewById(R.id.fldEditPhone);
        ddmBloodType = findViewById(R.id.ddmEditBloodType);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnDelete = findViewById(R.id.btnDeleteData);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmBloodType.setAdapter(adapter);

        loadCurrentData();

        btnSave.setOnClickListener(v -> saveChanges());
        findViewById(R.id.btnCancelProfile).setOnClickListener(v -> finish());
        findViewById(R.id.btnBackToDashboard).setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> deleteMyData());
    }

    private void loadCurrentData() {
        if (mAuth.getCurrentUser() == null) return;
        String userId = mAuth.getCurrentUser().getUid();
        
        mFirestore.collection("Donors").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Donor donor = documentSnapshot.toObject(Donor.class);
                        if (donor != null) {
                            fldName.setText(donor.getFullName());
                            fldPhone.setText(donor.getPhone());
                            int index = Arrays.asList(bloodTypes).indexOf(donor.getBloodType());
                            if (index >= 0) ddmBloodType.setSelection(index);
                        }
                    }
                });
    }

    private void saveChanges() {
        String name = fldName.getText().toString().trim();
        String phone = fldPhone.getText().toString().trim();
        
        int bloodTypeIndex = ddmBloodType.getSelectedItemPosition();
        if (bloodTypeIndex == 0) {
            Toast.makeText(this, "Please select your blood type", Toast.LENGTH_SHORT).show();
            return;
        }
        String bloodType = ddmBloodType.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", name);
        updates.put("phone", phone);
        updates.put("bloodType", bloodType);

        mFirestore.collection("Donors").document(userId).update(updates);

        mFirestore.collection("Users").document(userId).update("fullName", name)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditProfileActivity.this, "Profile Updated", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void deleteMyData() {
        if (mAuth.getCurrentUser() == null) return;
        String userId = mAuth.getCurrentUser().getUid();
        
        mFirestore.collection("Donors").document(userId).delete();
        mFirestore.collection("Users").document(userId).delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditProfileActivity.this, "Data Deleted Successfully", Toast.LENGTH_SHORT).show();
                    mAuth.signOut();
                    Intent intent = new Intent(EditProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(EditProfileActivity.this, "Error deleting data", Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
