package com.example.blooddonationapp;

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
import java.util.HashMap;
import java.util.Map;

public class StaffRegisterActivity extends AppCompatActivity {

    private EditText fldFullName, fldStaffId, udEmail, udPassword;
    private Spinner ddmHospitalName;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_register);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        fldFullName = findViewById(R.id.fldFullName);
        fldStaffId = findViewById(R.id.fldStaffId);
        ddmHospitalName = findViewById(R.id.ddmHospitalName);
        udEmail = findViewById(R.id.udRegEmail);
        udPassword = findViewById(R.id.udRegPassword);
        btnRegister = findViewById(R.id.btnStaffRegister);

        String[] hospitals = {"Select Hospital", "Nadi", "Lautoka", "Ba", "Sigatoka", "Suva"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hospitals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmHospitalName.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> registerStaff());
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
        
        findViewById(R.id.btnClearStaff).setOnClickListener(v -> {
            fldFullName.setText("");
            fldStaffId.setText("");
            ddmHospitalName.setSelection(0);
            udEmail.setText("");
            udPassword.setText("");
        });
    }

    private void registerStaff() {
        String name = fldFullName.getText().toString().trim();
        String staffId = fldStaffId.getText().toString().trim();
        
        int selectedHospitalIndex = ddmHospitalName.getSelectedItemPosition();
        if (selectedHospitalIndex == 0) {
            Toast.makeText(this, "Please select a hospital", Toast.LENGTH_SHORT).show();
            return;
        }
        String hospital = ddmHospitalName.getSelectedItem().toString();
        
        String email = udEmail.getText().toString().trim();
        String password = udPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(staffId) || 
            TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            udEmail.setError("Incorrect email address");
            return;
        }

        if (!email.toLowerCase().endsWith("@med.fj")) {
            udEmail.setError("Staff registration requires a @med.fj email");
            Toast.makeText(this, "Only authorized medical staff can register", Toast.LENGTH_LONG).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();

                        User user = new User(userId, name, email, "Staff");
                        mFirestore.collection("Users").document(userId).set(user);

                        Map<String, Object> staffData = new HashMap<>();
                        staffData.put("staffId", staffId);
                        staffData.put("hospitalName", hospital);
                        
                        mFirestore.collection("Staff").document(userId).set(staffData)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(StaffRegisterActivity.this, "Staff Registration Successful", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    } else {
                        Toast.makeText(StaffRegisterActivity.this, "Registration Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
