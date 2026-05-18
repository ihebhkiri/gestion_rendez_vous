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
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

// Espace d'accueil du patient connecte.
public class PatientHomeActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private TextView textGreeting;
    private ImageButton buttonNotifications;
    private MaterialCardView cardBookAppointment;
    private MaterialButton buttonAppointmentDetails;
    private TextView textAppointmentDateTime;
    private TextView textAppointmentDoctor;
    private TextView textAppointmentSpecialty;
    private RecyclerView recyclerRecentDoctors;
    private DoctorAdapter doctorAdapter;
    private final List<Doctor> doctors = new ArrayList<>();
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

    @Override
    protected void onResume() {
        super.onResume();
        // Recharge le dernier rendez-vous apres le retour depuis BookAppointmentActivity.
        loadLatestAppointment();
    }

    private void bindViews() {
        // Recupere les vues principales de l'ecran patient.
        textGreeting = findViewById(R.id.textGreeting);
        buttonNotifications = findViewById(R.id.buttonNotifications);
        cardBookAppointment = findViewById(R.id.cardBookAppointment);
        buttonAppointmentDetails = findViewById(R.id.buttonAppointmentDetails);
        textAppointmentDateTime = findViewById(R.id.textAppointmentDateTime);
        textAppointmentDoctor = findViewById(R.id.textAppointmentDoctor);
        textAppointmentSpecialty = findViewById(R.id.textAppointmentSpecialty);
        recyclerRecentDoctors = findViewById(R.id.recyclerRecentDoctors);
        navHome = findViewById(R.id.navHome);
        navSchedule = findViewById(R.id.navSchedule);
        navRecords = findViewById(R.id.navRecords);
        navProfile = findViewById(R.id.navProfile);
    }

    private void setupRecentDoctors() {
        doctorAdapter = new DoctorAdapter(doctors);
        // Liste horizontale comme dans la maquette HTML.
        recyclerRecentDoctors.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerRecentDoctors.setAdapter(doctorAdapter);
        loadDoctorsFromFirestore();
    }

    private void loadDoctorsFromFirestore() {
        // Charge tous les docteurs crees par l'admin depuis la collection users.
        firestore.collection("users")
                .whereEqualTo("role", "docteur")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    doctors.clear();

                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String uid = document.getString("uid");
                        String fullName = document.getString("fullName");
                        String specialty = document.getString("specialty");

                        if (uid == null || uid.trim().isEmpty()) {
                            uid = document.getId();
                        }
                        if (fullName == null || fullName.trim().isEmpty()) {
                            fullName = "Docteur";
                        }
                        if (specialty == null || specialty.trim().isEmpty()) {
                            specialty = "Specialite non precisee";
                        }

                        doctors.add(new Doctor(uid, fullName.trim(), specialty.trim()));
                    }

                    doctorAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(exception -> {
                    doctors.clear();
                    doctorAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "Impossible de charger les docteurs", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupClickListeners() {
        buttonNotifications.setOnClickListener(view -> logoutUser());

        cardBookAppointment.setOnClickListener(view -> {
            // Ouvre le formulaire qui cree un document dans appointments.
            Intent intent = new Intent(PatientHomeActivity.this, BookAppointmentActivity.class);
            startActivity(intent);
        });

        buttonAppointmentDetails.setOnClickListener(view -> {
            Intent intent = new Intent(PatientHomeActivity.this, PatientAppointmentsActivity.class);
            startActivity(intent);
        });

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

        // Lit user pour afficher le prenom du patient.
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

    }

    private void loadLatestAppointment() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        // Charge le dernier rendez-vous cree par ce patient.
        firestore.collection("appointments")
                .whereEqualTo("patientId", currentUser.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyAppointmentState();
                        return;
                    }

                    DocumentSnapshot latestAppointment = findLatestAppointment(queryDocumentSnapshots.getDocuments());
                    showAppointment(latestAppointment);
                })
                .addOnFailureListener(exception -> {
                    showAppointmentErrorState();
                    Toast.makeText(this, "Impossible de charger le rendez-vous", Toast.LENGTH_SHORT).show();
                });
    }

    private DocumentSnapshot findLatestAppointment(List<DocumentSnapshot> appointmentDocuments) {
        // Tri simple cote Java pour eviter un index Firestore composite patientId + createdAt.
        DocumentSnapshot latestAppointment = appointmentDocuments.get(0);

        for (DocumentSnapshot appointment : appointmentDocuments) {
            Timestamp currentCreatedAt = appointment.getTimestamp("createdAt");
            Timestamp latestCreatedAt = latestAppointment.getTimestamp("createdAt");

            if (latestCreatedAt == null) {
                latestAppointment = appointment;
                continue;
            }

            if (currentCreatedAt != null && currentCreatedAt.compareTo(latestCreatedAt) > 0) {
                latestAppointment = appointment;
            }
        }

        return latestAppointment;
    }

    private void showAppointment(DocumentSnapshot appointment) {
        String doctorName = getStringOrDefault(appointment, "doctorName", "Docteur");
        String specialty = getStringOrDefault(appointment, "specialty", "Specialite non precisee");
        String date = getStringOrDefault(appointment, "date", "Date non precisee");
        String time = getStringOrDefault(appointment, "time", "Heure non precisee");
        String status = getStringOrDefault(appointment, "status", "");

        textAppointmentDateTime.setText(date + " à " + time);
        textAppointmentDoctor.setText(doctorName);
        textAppointmentSpecialty.setText(formatSpecialtyWithStatus(specialty, status));
    }

    private void showEmptyAppointmentState() {
        textAppointmentDateTime.setText("Aucun rendez-vous prevu");
        textAppointmentDoctor.setText("Prenez votre premier rendez-vous");
        textAppointmentSpecialty.setText("En attente");
    }

    private void showAppointmentErrorState() {
        textAppointmentDateTime.setText("Rendez-vous indisponible");
        textAppointmentDoctor.setText("Impossible de charger les donnees");
        textAppointmentSpecialty.setText("Reessayez plus tard");
    }

    private String getStringOrDefault(DocumentSnapshot documentSnapshot, String fieldName, String defaultValue) {
        String value = documentSnapshot.getString(fieldName);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value.trim();
    }

    private String formatSpecialtyWithStatus(String specialty, String status) {
        if ("pending".equals(status)) {
            return specialty + " - En attente";
        }
        if ("accepted".equals(status)) {
            return specialty + " - Accepte";
        }
        if ("refused".equals(status)) {
            return specialty + " - Refuse";
        }

        return specialty;
    }

    private String extractFirstName(String fullName) {
        // Transforme "Iheb Hkiri" en "Iheb" pour le message de bienvenue.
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

    private void logoutUser() {
        firebaseAuth.signOut();
        Intent intent = new Intent(PatientHomeActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
