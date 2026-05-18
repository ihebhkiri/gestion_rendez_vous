package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Page qui affiche tous les rendez-vous du patient connecte.
public class PatientAppointmentsActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private ImageButton buttonBack;
    private RecyclerView recyclerPatientAppointments;
    private TextView textEmptyAppointments;
    private PatientAppointmentAdapter adapter;
    private final List<Appointment> appointments = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_patient_appointments);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupRecyclerView();
        setupClickListeners();
        loadPatientAppointments();
    }

    private void bindViews() {
        buttonBack = findViewById(R.id.buttonBack);
        recyclerPatientAppointments = findViewById(R.id.recyclerPatientAppointments);
        textEmptyAppointments = findViewById(R.id.textEmptyAppointments);
    }

    private void setupRecyclerView() {
        adapter = new PatientAppointmentAdapter(appointments);
        recyclerPatientAppointments.setLayoutManager(new LinearLayoutManager(this));
        recyclerPatientAppointments.setAdapter(adapter);
    }

    private void setupClickListeners() {
        buttonBack.setOnClickListener(view -> finish());
    }

    private void loadPatientAppointments() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        // Charge tous les rendez-vous du patient, puis trie cote Java.
        firestore.collection("appointments")
                .whereEqualTo("patientId", currentUser.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    appointments.clear();

                    List<DocumentSnapshot> appointmentDocuments = new ArrayList<>(queryDocumentSnapshots.getDocuments());
                    sortAppointmentsByCreatedAt(appointmentDocuments);

                    for (DocumentSnapshot document : appointmentDocuments) {
                        appointments.add(new Appointment(
                                getStringOrDefault(document, "id", document.getId()),
                                getStringOrDefault(document, "patientName", "Patient"),
                                getStringOrDefault(document, "doctorName", "Docteur"),
                                getStringOrDefault(document, "reason", "Motif non precise"),
                                getStringOrDefault(document, "date", "Date non precisee"),
                                getStringOrDefault(document, "time", "Heure non precisee"),
                                getStringOrDefault(document, "status", "pending"),
                                getStringOrDefault(document, "specialty", "Specialite non precisee")
                        ));
                    }

                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                })
                .addOnFailureListener(exception -> {
                    updateEmptyState();
                    Toast.makeText(this, "Impossible de charger les rendez-vous", Toast.LENGTH_SHORT).show();
                });
    }

    private void sortAppointmentsByCreatedAt(List<DocumentSnapshot> appointmentDocuments) {
        // Tri du plus recent au plus ancien sans demander d'index composite Firestore.
        Collections.sort(appointmentDocuments, (firstDocument, secondDocument) -> {
            Timestamp firstCreatedAt = firstDocument.getTimestamp("createdAt");
            Timestamp secondCreatedAt = secondDocument.getTimestamp("createdAt");

            if (firstCreatedAt == null && secondCreatedAt == null) {
                return 0;
            }
            if (firstCreatedAt == null) {
                return 1;
            }
            if (secondCreatedAt == null) {
                return -1;
            }

            return secondCreatedAt.compareTo(firstCreatedAt);
        });
    }

    private void updateEmptyState() {
        boolean isEmpty = appointments.isEmpty();
        textEmptyAppointments.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerPatientAppointments.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private String getStringOrDefault(DocumentSnapshot documentSnapshot, String fieldName, String defaultValue) {
        String value = documentSnapshot.getString(fieldName);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value.trim();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(PatientAppointmentsActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
