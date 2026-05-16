package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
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

// Ecran d'inscription reserve aux patients.
public class SignupPatientActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private ImageButton buttonBack;
    private TextInputEditText editTextFullName;
    private TextInputEditText editTextEmail;
    private TextInputEditText editTextPhone;
    private TextInputEditText editTextPassword;
    private TextInputEditText editTextConfirmPassword;
    private MaterialButton buttonSignupPatient;
    private TextView textLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Charge le formulaire d'inscription patient depuis le XML.
        setContentView(R.layout.activity_signup_patient);

        // FirebaseAuth cree le compte, Firestore stocke le profil patient.
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Evite que le contenu soit masque par les barres systeme.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupClickListeners();
    }

    private void bindViews() {
        // Lie les champs du formulaire aux variables Java.
        buttonBack = findViewById(R.id.buttonBack);
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        buttonSignupPatient = findViewById(R.id.buttonSignupPatient);
        textLogin = findViewById(R.id.textLogin);
    }

    private void setupClickListeners() {
        // Ferme l'inscription et revient a l'ecran precedent.
        buttonBack.setOnClickListener(view -> finish());

        // Lance la validation puis la creation du compte patient.
        buttonSignupPatient.setOnClickListener(view -> signupPatient());

        // Redirige vers la connexion si le patient a deja un compte.
        textLogin.setOnClickListener(view -> {
            Intent intent = new Intent(SignupPatientActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void signupPatient() {
        // Recupere les donnees saisies avant de les verifier.
        String fullName = getText(editTextFullName);
        String email = getText(editTextEmail);
        String phone = getText(editTextPhone);
        String password = getText(editTextPassword);
        String confirmPassword = getText(editTextConfirmPassword);

        if (fullName.isEmpty()) {
            editTextFullName.setError("Veuillez entrer votre nom complet");
            return;
        }

        if (email.isEmpty()) {
            editTextEmail.setError("Veuillez entrer votre email");
            return;
        }

        if (phone.isEmpty()) {
            editTextPhone.setError("Veuillez entrer votre telephone");
            return;
        }

        if (password.isEmpty()) {
            editTextPassword.setError("Veuillez entrer un mot de passe");
            return;
        }

        if (confirmPassword.isEmpty()) {
            editTextConfirmPassword.setError("Veuillez confirmer le mot de passe");
            return;
        }

        if (!password.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return;
        }

        // Firebase impose au moins 6 caracteres pour un mot de passe email/password.
        if (password.length() < 6) {
            editTextPassword.setError("Le mot de passe doit contenir au moins 6 caracteres");
            return;
        }

        setLoading(true);

        // Cree le compte d'authentification avec email et mot de passe.
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();

                    if (firebaseUser == null) {
                        setLoading(false);
                        Toast.makeText(this, "Compte cree, mais utilisateur introuvable", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Utilise le UID Firebase comme identifiant du document Firestore.
                    savePatientInFirestore(firebaseUser.getUid(), fullName, email, phone);
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    showSignupError(exception);
                });
    }

    private void savePatientInFirestore(String uid, String fullName, String email, String phone) {
        // Prepare le document users/{uid} avec le role patient.
        Map<String, Object> patient = new HashMap<>();
        patient.put("uid", uid);
        patient.put("fullName", fullName);
        patient.put("email", email);
        patient.put("phone", phone);
        patient.put("role", "patient");
        patient.put("createdAt", FieldValue.serverTimestamp());

        // set() est utilise car on choisit nous-memes l'id du document : le UID.
        firestore.collection("users")
                .document(uid)
                .set(patient)
                .addOnSuccessListener(unused -> {
                    // Apres inscription, l'utilisateur revient se connecter normalement.
                    firebaseAuth.signOut();
                    Toast.makeText(this, "Compte patient cree avec succes", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(SignupPatientActivity.this, LoginActivity.class);
                    // Nettoie la navigation pour eviter de revenir au formulaire apres succes.
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    Toast.makeText(this, "Erreur Firestore : " + exception.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showSignupError(Exception exception) {
        // Affiche des messages adaptes aux erreurs d'inscription les plus courantes.
        if (exception instanceof FirebaseAuthUserCollisionException) {
            editTextEmail.setError("Cet email est deja utilise");
            return;
        }

        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            editTextEmail.setError("Adresse email invalide");
            return;
        }

        Toast.makeText(this, "Erreur d'inscription : " + exception.getMessage(), Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean isLoading) {
        // Desactive le bouton pendant l'appel Firebase pour eviter deux inscriptions.
        buttonSignupPatient.setEnabled(!isLoading);
        buttonSignupPatient.setText(isLoading ? "Creation du compte..." : "Creer mon compte");
    }

    private String getText(TextInputEditText editText) {
        // Centralise la lecture propre des champs texte.
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
