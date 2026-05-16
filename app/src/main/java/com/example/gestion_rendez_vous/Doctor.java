package com.example.gestion_rendez_vous;

// Modele simple utilise pour afficher un medecin dans la liste RecyclerView.
public class Doctor {

    private final String name;
    private final String specialty;

    public Doctor(String name, String specialty) {
        this.name = name;
        this.specialty = specialty;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }
}
