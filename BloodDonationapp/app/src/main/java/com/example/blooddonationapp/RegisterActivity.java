package com.example.blooddonationapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private EditText fldFullName, fldAge, fldPhone, udEmail, udPassword;
    private RadioGroup rgGender;
    private Spinner ddmBloodType;
    private CheckBox cbTerms;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        fldFullName = findViewById(R.id.fldFullName);
        fldAge = findViewById(R.id.fldAge);
        fldPhone = findViewById(R.id.fldPhone);
        udEmail = findViewById(R.id.udRegEmail);
        udPassword = findViewById(R.id.udRegPassword);
        rgGender = findViewById(R.id.rgGender);
        ddmBloodType = findViewById(R.id.ddmBloodType);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegister = findViewById(R.id.btnDonorRegister);
        Button btnBack = findViewById(R.id.btnBackToLogin);

        String[] bloodTypes = {"Please select your blood type", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ddmBloodType.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> registerUser());
        btnBack.setOnClickListener(v -> finish());

        findViewById(R.id.btnClearDonor).setOnClickListener(v -> {
            fldFullName.setText("");
            fldAge.setText("");
            rgGender.clearCheck();
            ddmBloodType.setSelection(0);
            fldPhone.setText("");
            udEmail.setText("");
            udPassword.setText("");
            cbTerms.setChecked(false);
        });
    }

    private void registerUser() {
        String name = fldFullName.getText().toString().trim();
        String ageStr = fldAge.getText().toString().trim();
        String phone = fldPhone.getText().toString().trim();
        String email = udEmail.getText().toString().trim();
        String password = udPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(phone) || 
            TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            udEmail.setError("Incorrect email address");
            return;
        }

        int age = Integer.parseInt(ageStr);
        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        RadioButton rbGender = findViewById(selectedGenderId);
        String gender = rbGender != null ? rbGender.getText().toString() : "Unknown";
        
        int bloodTypeIndex = ddmBloodType.getSelectedItemPosition();
        if (bloodTypeIndex == 0) {
            Toast.makeText(this, "Please select your blood type", Toast.LENGTH_SHORT).show();
            return;
        }
        String bloodType = ddmBloodType.getSelectedItem().toString();

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please accept the Terms and Conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        
                        User user = new User(userId, name, email, "Donor");
                        mFirestore.collection("Users").document(userId).set(user);

                        Donor donor = new Donor(userId, name, age, gender, bloodType, phone, email);
                        mFirestore.collection("Donors").document(userId).set(donor)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
