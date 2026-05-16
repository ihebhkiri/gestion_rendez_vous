package com.example.gestion_rendez_vous;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Ecran simple qui permet au patient de demander un rendez-vous.
public class BookAppointmentActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private ImageButton buttonBack;
    private Spinner spinnerDoctors;
    private TextInputEditText editTextReason;
    private TextInputEditText editTextDate;
    private TextInputEditText editTextTime;
    private MaterialButton buttonConfirmAppointment;

    private final List<Doctor> doctors = new ArrayList<>();
    private ArrayAdapter<Doctor> doctorAdapter;
    private String patientFullName = "Patient";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        bindViews();
        setupSpinner();
        setupClickListeners();
        loadCurrentPatient();
        loadDoctors();
    }

    private void bindViews() {
        // Lie les vues XML afin de lire les champs et reagir aux clics.
        buttonBack = findViewById(R.id.buttonBack);
        spinnerDoctors = findViewById(R.id.spinnerDoctors);
        editTextReason = findViewById(R.id.editTextReason);
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);
        buttonConfirmAppointment = findViewById(R.id.buttonConfirmAppointment);
    }

    private void setupSpinner() {
        doctors.add(new Doctor("", "Selectionnez un docteur", ""));

        doctorAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                doctors
        );
        doctorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDoctors.setAdapter(doctorAdapter);
    }

    private void setupClickListeners() {
        buttonBack.setOnClickListener(view -> finish());

        editTextDate.setOnClickListener(view -> showDatePicker());

        buttonConfirmAppointment.setOnClickListener(view -> saveAppointment());
    }

    private void showDatePicker() {
        // Le DatePicker evite les dates mal formatees comme 20052026.
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(
                            Locale.FRANCE,
                            //Afficher un nombre entier sur 2 chiffres.
                            "%02d/%02d/%04d",
                            selectedDay,
                            // Parce qu’Android compte les mois à partir de 0.
                            selectedMonth + 1,
                            selectedYear
                    );
                    editTextDate.setText(formattedDate);
                },
                year,
                month,
                day
        );
        datePickerDialog.show();

    }

    private void loadCurrentPatient() {
        // Un rendez-vous doit toujours etre associe au patient connecte.
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String fullName = documentSnapshot.getString("fullName");
                    if (fullName != null && !fullName.trim().isEmpty()) {
                        patientFullName = fullName.trim();
                    }
                })
                .addOnFailureListener(exception ->
                        Toast.makeText(this, "Impossible de charger le patient", Toast.LENGTH_SHORT).show()
                );
    }

    private void loadDoctors() {
        // Les docteurs sont des utilisateurs avec role = "docteur".
        firestore.collection("users")
                .whereEqualTo("role", "docteur")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    doctors.clear();
                    doctors.add(new Doctor("", "Selectionnez un docteur", ""));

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
                        if (specialty == null) {
                            specialty = "";
                        }

                        doctors.add(new Doctor(uid, fullName.trim(), specialty.trim()));
                    }

                    doctorAdapter.notifyDataSetChanged();

                    if (doctors.size() == 1) {
                        Toast.makeText(this, "Aucun docteur disponible", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(exception ->
                        Toast.makeText(this, "Impossible de charger les docteurs", Toast.LENGTH_SHORT).show()
                );
    }

    private void saveAppointment() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        String reason = getTextValue(editTextReason);
        String date = getTextValue(editTextDate);
        String time = getTextValue(editTextTime);
        Doctor selectedDoctor = (Doctor) spinnerDoctors.getSelectedItem();

        if (!validateInputs(reason, date, time, selectedDoctor)) {
            return;
        }

        buttonConfirmAppointment.setEnabled(false);

        DocumentReference appointmentRef = firestore.collection("appointments").document();

        Map<String, Object> appointment = new HashMap<>();
        appointment.put("id", appointmentRef.getId());
        appointment.put("patientId", currentUser.getUid());
        appointment.put("patientName", patientFullName);
        appointment.put("doctorId", selectedDoctor.getUid());
        appointment.put("doctorName", selectedDoctor.getName());
        appointment.put("specialty", selectedDoctor.getSpecialty());
        appointment.put("reason", reason);
        appointment.put("date", date);
        appointment.put("time", time);
        appointment.put("status", "pending");
        appointment.put("createdAt", FieldValue.serverTimestamp());

        // Cree le document appointments/{appointmentId} dans Firestore.
        appointmentRef.set(appointment)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Rendez-vous crée avec succés", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(exception -> {
                    buttonConfirmAppointment.setEnabled(true);
                    Toast.makeText(this, "Erreur lors de la creation du rendez-vous", Toast.LENGTH_SHORT).show();
                });
    }

    private boolean validateInputs(String reason, String date, String time, Doctor selectedDoctor) {
        if (reason.isEmpty()) {
            editTextReason.setError("Motif obligatoire");
            return false;
        }

        if (date.isEmpty()) {
            editTextDate.setError("Date obligatoire");
            return false;
        }

        if (time.isEmpty()) {
            editTextTime.setError("Heure obligatoire");
            return false;
        }

        if (selectedDoctor == null || selectedDoctor.getUid().isEmpty()) {
            Toast.makeText(this, "Selectionnez un docteur", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private String getTextValue(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(BookAppointmentActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
