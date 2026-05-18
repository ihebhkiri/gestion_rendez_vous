package com.example.gestion_rendez_vous;

// Modele simple pour afficher un rendez-vous dans l'espace docteur.
public class Appointment {

    private final String id;
    private final String patientName;
    private final String doctorName;
    private final String reason;
    private final String date;
    private final String time;
    private final String status;
    private final String specialty;

    public Appointment(String id, String patientName, String reason, String date, String time, String status, String specialty) {
        this(id, patientName, "", reason, date, time, status, specialty);
    }

    public Appointment(String id, String patientName, String doctorName, String reason, String date, String time, String status, String specialty) {
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.reason = reason;
        this.date = date;
        this.time = time;
        this.status = status;
        this.specialty = specialty;
    }

    public String getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getReason() {
        return reason;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public String getSpecialty() {
        return specialty;
    }
}
