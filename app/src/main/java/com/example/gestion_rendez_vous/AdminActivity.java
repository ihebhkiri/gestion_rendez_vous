package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

// Espace admin : creation des comptes docteurs.
public class AdminActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private TextInputEditText editTextFullName;
    private TextInputEditText editTextEmail;
    private TextInputEditText editTextPhone;
    private TextInputEditText editTextSpecialty;
    private TextInputEditText editTextPassword;
    private TextInputEditText editTextConfirmPassword;
    private MaterialButton buttonCreateDoctor;
    private ImageButton buttonAdminInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupClickListeners();
    }

    private void bindViews() {
        // Lie les champs du formulaire admin aux variables Java.
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextSpecialty = findViewById(R.id.editTextSpecialty);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        buttonCreateDoctor = findViewById(R.id.buttonCreateDoctor);
        buttonAdminInfo = findViewById(R.id.buttonAdminInfo);
    }

    private void setupClickListeners() {
        buttonCreateDoctor.setOnClickListener(view -> createDoctor());
        buttonAdminInfo.setOnClickListener(view -> logoutUser());
    }

    private void createDoctor() {
        String fullName = getText(editTextFullName);
        String email = getText(editTextEmail);
        String phone = getText(editTextPhone);
        String specialty = getText(editTextSpecialty);
        String password = getText(editTextPassword);
        String confirmPassword = getText(editTextConfirmPassword);

        if (!validateInputs(fullName, email, phone, specialty, password, confirmPassword)) {
            return;
        }

        setLoading(true);

        // Cree le compte Firebase Authentication du docteur.
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser doctorUser = authResult.getUser();

                    if (doctorUser == null) {
                        setLoading(false);
                        Toast.makeText(this, "Compte cree, mais docteur introuvable", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveDoctorInFirestore(doctorUser.getUid(), fullName, email, phone, specialty);
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    showCreateDoctorError(exception);
                });
    }

    private boolean validateInputs(String fullName, String email, String phone, String specialty, String password, String confirmPassword) {
        if (fullName.isEmpty()) {
            editTextFullName.setError("Veuillez entrer le nom complet");
            return false;
        }

        if (email.isEmpty()) {
            editTextEmail.setError("Veuillez entrer l'email");
            return false;
        }

        if (phone.isEmpty()) {
            editTextPhone.setError("Veuillez entrer le telephone");
            return false;
        }

        if (specialty.isEmpty()) {
            editTextSpecialty.setError("Veuillez entrer la specialite");
            return false;
        }

        if (password.isEmpty()) {
            editTextPassword.setError("Veuillez entrer un mot de passe");
            return false;
        }

        if (confirmPassword.isEmpty()) {
            editTextConfirmPassword.setError("Veuillez confirmer le mot de passe");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return false;
        }

        if (password.length() < 6) {
            editTextPassword.setError("Le mot de passe doit contenir au moins 6 caracteres");
            return false;
        }

        return true;
    }

    private void saveDoctorInFirestore(String uid, String fullName, String email, String phone, String specialty) {
        // Prepare le document user  avec le role docteur.
        Map<String, Object> doctor = new HashMap<>();
        doctor.put("uid", uid);
        doctor.put("fullName", fullName);
        doctor.put("email", email);
        doctor.put("phone", phone);
        doctor.put("specialty", specialty);
        doctor.put("role", "docteur");
        doctor.put("createdAt", FieldValue.serverTimestamp());

        firestore.collection("users")
                .document(uid)
                .set(doctor)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Compte docteur cree avec succes", Toast.LENGTH_SHORT).show();
                    redirectToLoginAfterDoctorCreation();
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    Toast.makeText(this, "Erreur Firestore : " + exception.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void redirectToLoginAfterDoctorCreation() {
        // Firebase connecte le docteur cree : on deconnecte puis on revient a Login.
        firebaseAuth.signOut();
        Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void logoutUser() {
        firebaseAuth.signOut();
        Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showCreateDoctorError(Exception exception) {
        if (exception instanceof FirebaseAuthUserCollisionException) {
            editTextEmail.setError("Cet email est deja utilise");
            return;
        }

        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            editTextEmail.setError("Adresse email invalide");
            return;
        }

        Toast.makeText(this, "Erreur creation docteur : " + exception.getMessage(), Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean isLoading) {
        buttonCreateDoctor.setEnabled(!isLoading);
        buttonCreateDoctor.setText(isLoading ? "Creation du docteur..." : "Creer le docteur");
    }

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
