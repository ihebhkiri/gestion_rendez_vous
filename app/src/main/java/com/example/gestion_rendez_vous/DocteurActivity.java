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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Espace du docteur : consultation et traitement des rendez-vous recus.
public class DocteurActivity extends AppCompatActivity implements AppointmentAdapter.OnAppointmentActionListener {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private RecyclerView recyclerAppointments;
    private TextView textEmptyAppointments;
    private ImageButton buttonDocteurLogout;
    private AppointmentAdapter appointmentAdapter;
    private final List<Appointment> appointments = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_docteur);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void bindViews() {
        // Recupere les vues principales de l'ecran docteur.
        recyclerAppointments = findViewById(R.id.recyclerAppointments);
        textEmptyAppointments = findViewById(R.id.textEmptyAppointments);
        buttonDocteurLogout = findViewById(R.id.buttonDocteurLogout);
    }

    private void setupRecyclerView() {
        appointmentAdapter = new AppointmentAdapter(appointments, this);
        recyclerAppointments.setLayoutManager(new LinearLayoutManager(this));
        recyclerAppointments.setAdapter(appointmentAdapter);
        buttonDocteurLogout.setOnClickListener(view -> logoutUser());
    }

    private void loadAppointments() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        // Charge les rendez-vous destines au docteur connecte.
        firestore.collection("appointments")
                .whereEqualTo("doctorId", currentUser.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    appointments.clear();

                    List<DocumentSnapshot> appointmentDocuments = new ArrayList<>(queryDocumentSnapshots.getDocuments());
                    sortAppointmentsByCreatedAt(appointmentDocuments);

                    for (DocumentSnapshot document : appointmentDocuments) {
                        appointments.add(new Appointment(
                                getStringOrDefault(document, "id", document.getId()),
                                getStringOrDefault(document, "patientName", "Patient"),
                                getStringOrDefault(document, "reason", "Motif non precise"),
                                getStringOrDefault(document, "date", "Date non precisee"),
                                getStringOrDefault(document, "time", "Heure non precisee"),
                                getStringOrDefault(document, "status", "pending"),
                                getStringOrDefault(document, "specialty", "Specialite non precisee")
                        ));
                    }

                    appointmentAdapter.notifyDataSetChanged();
                    updateEmptyState();
                })
                .addOnFailureListener(exception -> {
                    updateEmptyState();
                    Toast.makeText(this, "Impossible de charger les rendez-vous", Toast.LENGTH_SHORT).show();
                });
    }

    private void sortAppointmentsByCreatedAt(List<DocumentSnapshot> appointmentDocuments) {
        // Tri cote Java pour eviter un index Firestore composite doctorId + createdAt.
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

    @Override
    public void onAccept(Appointment appointment) {
        updateAppointmentStatus(appointment, "accepted");
    }

    @Override
    public void onRefuse(Appointment appointment) {
        updateAppointmentStatus(appointment, "refused");
    }

    private void updateAppointmentStatus(Appointment appointment, String newStatus) {
        // Modifie seulement le statut du rendez-vous selectionne.
        firestore.collection("appointments")
                .document(appointment.getId())
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Statut du rendez-vous mis a jour", Toast.LENGTH_SHORT).show();
                    loadAppointments();
                })
                .addOnFailureListener(exception ->
                        Toast.makeText(this, "Impossible de mettre a jour le statut", Toast.LENGTH_SHORT).show()
                );
    }

    private void updateEmptyState() {
        boolean isEmpty = appointments.isEmpty();
        textEmptyAppointments.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerAppointments.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private String getStringOrDefault(DocumentSnapshot documentSnapshot, String fieldName, String defaultValue) {
        String value = documentSnapshot.getString(fieldName);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value.trim();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(DocteurActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void logoutUser() {
        firebaseAuth.signOut();
        Intent intent = new Intent(DocteurActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
