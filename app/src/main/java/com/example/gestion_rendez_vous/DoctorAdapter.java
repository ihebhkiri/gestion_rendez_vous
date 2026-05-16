package com.example.gestion_rendez_vous;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Adapter qui transforme une liste de Doctor en cartes visibles dans le RecyclerView.
public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private final List<Doctor> doctors;

    public DoctorAdapter(List<Doctor> doctors) {
        this.doctors = doctors;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Cree une carte medecin a partir du layout XML item_doctor.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        // Remplit la carte avec les donnees du medecin correspondant.
        Doctor doctor = doctors.get(position);
        holder.textDoctorName.setText(doctor.getName());
        holder.textDoctorSpecialty.setText(doctor.getSpecialty());
    }

    @Override
    public int getItemCount() {
        // Indique au RecyclerView combien de cartes afficher.
        return doctors.size();
    }

    // ViewHolder garde les references des vues d'une carte pour eviter des findViewById repetes.
    static class DoctorViewHolder extends RecyclerView.ViewHolder {

        private final TextView textDoctorName;
        private final TextView textDoctorSpecialty;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            textDoctorName = itemView.findViewById(R.id.textDoctorName);
            textDoctorSpecialty = itemView.findViewById(R.id.textDoctorSpecialty);
        }
    }
}
