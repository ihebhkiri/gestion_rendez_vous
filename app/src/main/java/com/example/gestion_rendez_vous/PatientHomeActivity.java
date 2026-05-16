package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

// Espace d'accueil du patient connecte.
public class PatientHomeActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private TextView textGreeting;
    private EditText editTextSearch;
    private ImageButton buttonNotifications;
    private MaterialCardView cardBookAppointment;
    private MaterialButton buttonAppointmentDetails;
    private RecyclerView recyclerRecentDoctors;
    private LinearLayout  navHome;
    private LinearLayout  navSchedule;
    private LinearLayout  navRecords;
    private LinearLayout navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Charge le tableau de bord patient.
        setContentView(R.layout.activity_patient_home);

        // Auth sert a connaitre l'utilisateur courant, Firestore a charger son profil.
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Ajuste le layout pour les barres systeme.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupRecentDoctors();
        setupClickListeners();
        loadConnectedPatientName();
    }

    private void bindViews() {
        // Recupere les vues principales de l'ecran patient.
        textGreeting = findViewById(R.id.textGreeting);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonNotifications = findViewById(R.id.buttonNotifications);
        cardBookAppointment = findViewById(R.id.cardBookAppointment);
        buttonAppointmentDetails = findViewById(R.id.buttonAppointmentDetails);
        recyclerRecentDoctors = findViewById(R.id.recyclerRecentDoctors);
        navHome = findViewById(R.id.navHome);
        navSchedule = findViewById(R.id.navSchedule);
        navRecords = findViewById(R.id.navRecords);
        navProfile = findViewById(R.id.navProfile);
    }

    private void setupRecentDoctors() {
        // Donnees temporaires en attendant le chargement depuis Firestore.
        List<Doctor> doctors = new ArrayList<>();
        doctors.add(new Doctor("Dr. Dubois", "Generaliste"));
        doctors.add(new Doctor("Dr. Leroux", "Dermatologue"));

        DoctorAdapter adapter = new DoctorAdapter(doctors);
        // Liste horizontale comme dans la maquette HTML.
        recyclerRecentDoctors.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerRecentDoctors.setAdapter(adapter);
    }

    private void setupClickListeners() {
        // Actions temporaires : les vrais ecrans seront branches plus tard.
        buttonNotifications.setOnClickListener(view ->
                Toast.makeText(this, "Notifications a ajouter", Toast.LENGTH_SHORT).show()
        );

        cardBookAppointment.setOnClickListener(view -> {
            // Ouvre le formulaire qui cree un document dans appointments.
            Intent intent = new Intent(PatientHomeActivity.this, BookAppointmentActivity.class);
            startActivity(intent);
        });

        buttonAppointmentDetails.setOnClickListener(view ->
                Toast.makeText(this, "Details du rendez-vous a ajouter", Toast.LENGTH_SHORT).show()
        );

        navHome.setOnClickListener(view ->
                Toast.makeText(this, "Accueil patient", Toast.LENGTH_SHORT).show()
        );

        navSchedule.setOnClickListener(view ->
                Toast.makeText(this, "Planning a ajouter", Toast.LENGTH_SHORT).show()
        );

        navRecords.setOnClickListener(view ->
                Toast.makeText(this, "Dossiers a ajouter", Toast.LENGTH_SHORT).show()
        );

        navProfile.setOnClickListener(view ->
                Toast.makeText(this, "Profil a ajouter", Toast.LENGTH_SHORT).show()
        );
    }

    private void loadConnectedPatientName() {
        // Verifie que l'espace patient est ouvert par un utilisateur connecte.
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        textGreeting.setText("Bonjour, Patient !");

        // Lit users/{uid} pour afficher le prenom du patient.
        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String fullName = documentSnapshot.getString("fullName");
                    String firstName = extractFirstName(fullName);
                    textGreeting.setText("Bonjour, " + firstName + " !");
                })
                .addOnFailureListener(exception -> {
                    textGreeting.setText("Bonjour, Patient !");
                    Toast.makeText(this, "Impossible de charger le nom patient", Toast.LENGTH_SHORT).show();
                });

        // TODO Projet etudiant : charger les rendez-vous depuis appointments avec patientId == uid.
    }

    private String extractFirstName(String fullName) {
        // Transforme "Jean Dupont" en "Jean" pour le message de bienvenue.
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Patient";
        }

        String[] parts = fullName.trim().split(" ");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "Patient";
        }

        return parts[0];
    }

    private void redirectToLogin() {
        // Si aucune session n'existe, on securise l'acces a l'espace patient.
        Intent intent = new Intent(PatientHomeActivity.this, LoginActivity.class);
        // Evite que l'utilisateur revienne a l'espace patient avec le bouton retour.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
