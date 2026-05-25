package com.example.blooddonationapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmergencyRequestActivity extends AppCompatActivity {

    private Spinner ddmHospital, ddmBloodType;
    private EditText fldDetails, fldContact;
    private FirebaseFirestore mFirestore;
    private final List<Hospital> hospitalList = new ArrayList<>();
    private final List<String> hospitalNames = new ArrayList<>();
    private ArrayAdapter<String> hospAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_request);

        mFirestore = FirebaseFirestore.getInstance();

        ddmHospital = findViewById(R.id.ddmHospSelection);
        ddmBloodType = findViewById(R.id.ddmReqBloodType);
        fldDetails = findViewById(R.id.fldEmergencyDetails);
        fldContact = findViewById(R.id.fldEmergencyContact);
        Button btnSend = findViewById(R.id.btnSendRequest);
        Button btnClear = findViewById(R.id.btnClearEmergency);
        Button btnBack = findViewById(R.id.btnBackToDashboard);

        hospitalNames.add("Select hospital need of blood donation");
        hospAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hospitalNames);
        hospAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmHospital.setAdapter(hospAdapter);
        loadHospitalsFromFirestore();

        String[] bloodTypes = {"Please select blood type", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmBloodType.setAdapter(bloodAdapter);

        btnSend.setOnClickListener(v -> sendRequest());
        btnBack.setOnClickListener(v -> finish());
        
        btnClear.setOnClickListener(v -> {
            ddmHospital.setSelection(0);
            ddmBloodType.setSelection(0);
            fldDetails.setText("");
            fldContact.setText("");
        });
    }

    private void loadHospitalsFromFirestore() {
        mFirestore.collection("Hospitals").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    hospitalList.clear();
                    hospitalNames.clear();
                    hospitalNames.add("Select hospital need of blood donation");
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Hospital h = doc.toObject(Hospital.class);
                        if (h != null) {
                            hospitalList.add(h);
                            hospitalNames.add(h.getName());
                        }
                    }
                    hospAdapter.notifyDataSetChanged();
                });
    }

    private void sendRequest() {
        int hospPos = ddmHospital.getSelectedItemPosition();
        if (hospPos == 0) {
            Toast.makeText(this, "Please select a hospital", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ddmBloodType.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select blood type", Toast.LENGTH_SHORT).show();
            return;
        }

        Hospital selectedHosp = hospitalList.get(hospPos - 1);
        String bloodType = ddmBloodType.getSelectedItem().toString();
        String details = fldDetails.getText().toString().trim();
        String emergencyContact = fldContact.getText().toString().trim();

        if (TextUtils.isEmpty(details) || TextUtils.isEmpty(emergencyContact)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> requestData = new HashMap<>();
        requestData.put("hospitalName", selectedHosp.getName());
        requestData.put("hospitalAddress", selectedHosp.getAddress());
        requestData.put("hospitalContact", selectedHosp.getContact());
        requestData.put("hospitalLocation", selectedHosp.getLocationDetails());
        requestData.put("bloodType", bloodType);
        requestData.put("details", details);
        requestData.put("emergencyContact", emergencyContact);
        requestData.put("timestamp", System.currentTimeMillis());
        requestData.put("status", "Pending");

        mFirestore.collection("EmergencyRequests").add(requestData)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("requestId", documentReference.getId());
                    Toast.makeText(EmergencyRequestActivity.this, "Emergency Request Sent Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(EmergencyRequestActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
