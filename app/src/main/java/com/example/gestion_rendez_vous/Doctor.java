package com.example.gestion_rendez_vous;

// Modele simple utilise pour afficher un medecin dans la liste RecyclerView.
public class Doctor {

    private final String uid;
    private final String name;
    private final String specialty;

    public Doctor(String name, String specialty) {
        this("", name, specialty);
    }

    public Doctor(String uid, String name, String specialty) {
        this.uid = uid;
        this.name = name;
        this.specialty = specialty;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    @Override
    public String toString() {
        // Le Spinner utilise ce texte pour afficher chaque docteur.
        if (specialty == null || specialty.trim().isEmpty()) {
            return name;
        }

        return name + " - " + specialty;
    }
}
