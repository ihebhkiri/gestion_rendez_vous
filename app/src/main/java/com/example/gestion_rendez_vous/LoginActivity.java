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
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

// Ecran de connexion commun aux patients, medecins et administrateurs.
public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private ImageButton buttonBack;
    private TextInputEditText editTextEmail;
    private TextInputEditText editTextPassword;
    private MaterialButton buttonLogin;
    private TextView textForgotPassword;
    private MaterialButton buttonSignupPatient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Charge le formulaire de connexion depuis le fichier XML.
        setContentView(R.layout.activity_login);

        // FirebaseAuth verifie l'identite, Firestore permet de lire le role.
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Evite que le contenu passe sous la barre de statut ou la barre de navigation.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupClickListeners();
    }

    private void bindViews() {
        // Lie les composants XML aux variables Java pour pouvoir les utiliser.
        buttonBack = findViewById(R.id.buttonBack);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        textForgotPassword = findViewById(R.id.textForgotPassword);
        buttonSignupPatient = findViewById(R.id.buttonSignupPatient);
    }

    private void setupClickListeners() {
        // Retourne a l'ecran precedent.
        buttonBack.setOnClickListener(view -> finish());

        // Lance la connexion Firebase.
        buttonLogin.setOnClickListener(view -> loginUser());

        // Seuls les patients peuvent creer eux-memes un compte.
        buttonSignupPatient.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, SignupPatientActivity.class);
            startActivity(intent);
        });

        // TODO Projet etudiant : utiliser FirebaseAuth.sendPasswordResetEmail(email).
        textForgotPassword.setOnClickListener(view ->
                Toast.makeText(this, "Reinitialisation du mot de passe a ajouter", Toast.LENGTH_SHORT).show()
        );
    }

    private void loginUser() {
        // Nettoie les valeurs saisies avant la validation.
        String email = getText(editTextEmail);
        String password = getText(editTextPassword);

        if (email.isEmpty()) {
            editTextEmail.setError("Veuillez entrer votre email");
            return;
        }

        if (password.isEmpty()) {
            editTextPassword.setError("Veuillez entrer votre mot de passe");
            return;
        }

        setLoading(true);

        // Authentifie l'utilisateur avec Firebase Authentication.
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();

                    if (user == null) {
                        setLoading(false);
                        Toast.makeText(this, "Utilisateur introuvable", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    loadUserRoleAndRedirect(user.getUid());
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    showLoginError(exception);
                });
    }

    private void loadUserRoleAndRedirect(String uid) {
        // Recupere le profil Firestore pour connaitre le role de l'utilisateur connecte.
        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    setLoading(false);

                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "Profil utilisateur introuvable", Toast.LENGTH_LONG).show();
                        firebaseAuth.signOut();
                        return;
                    }

                    String role = documentSnapshot.getString("role");

                    // Pour le moment, seul l'espace patient est implemente.
                    if ("patient".equals(role)) {
                        Intent intent = new Intent(LoginActivity.this, PatientHomeActivity.class);
                        // Nettoie la pile afin d'eviter un retour vers LoginActivity apres connexion.
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                        return;
                    }
                    if ("admin".equals(role)) {
                        Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                        // Nettoie la pile afin d'eviter un retour vers LoginActivity apres connexion.
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                        return;
                    }
                    if ("docteur".equals(role)) {
                        Intent intent = new Intent(LoginActivity.this, DocteurActivity.class);
                        // Nettoie la pile afin d'eviter un retour vers LoginActivity apres connexion.
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                        return;
                    }

                    // Les redirections doctor/admin seront ajoutees quand leurs ecrans existeront.
                    Toast.makeText(this, "Role non pris en charge pour le moment : " + role, Toast.LENGTH_LONG).show();
                    firebaseAuth.signOut();
                })
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    Toast.makeText(this, "Erreur Firestore : " + exception.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoginError(Exception exception) {
        // Traduit les erreurs Firebase en messages plus simples pour l'utilisateur.
        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
            return;
        }

        if (exception instanceof FirebaseAuthInvalidUserException) {
            Toast.makeText(this, "Aucun compte trouve avec cet email", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Erreur de connexion : " + exception.getMessage(), Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean isLoading) {
        // Bloque le bouton pendant les appels reseau pour eviter les doubles clics.
        buttonLogin.setEnabled(!isLoading);
        buttonLogin.setText(isLoading ? "Connexion..." : "Se connecter");
    }

    private String getText(TextInputEditText editText) {
        // Evite les null et supprime les espaces inutiles.
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
