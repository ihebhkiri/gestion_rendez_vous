package com.example.gestion_rendez_vous;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Adapter simple pour afficher les rendez-vous du patient sans actions docteur.
public class PatientAppointmentAdapter extends RecyclerView.Adapter<PatientAppointmentAdapter.PatientAppointmentViewHolder> {

    private final List<Appointment> appointments;

    public PatientAppointmentAdapter(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    @NonNull
    @Override
    public PatientAppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment_patient, parent, false);
        return new PatientAppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientAppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);

        holder.textDoctorName.setText(appointment.getDoctorName());
        holder.textSpecialty.setText(appointment.getSpecialty());
        holder.textReason.setText("Motif : " + appointment.getReason());
        holder.textDateTime.setText(appointment.getDate() + " a " + appointment.getTime());
        holder.textStatus.setText("Statut : " + getStatusLabel(appointment.getStatus()));
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    private String getStatusLabel(String status) {
        if ("accepted".equals(status)) {
            return "Accepte";
        }
        if ("refused".equals(status)) {
            return "Refuse";
        }
        return "En attente";
    }

    static class PatientAppointmentViewHolder extends RecyclerView.ViewHolder {

        private final TextView textDoctorName;
        private final TextView textSpecialty;
        private final TextView textReason;
        private final TextView textDateTime;
        private final TextView textStatus;

        public PatientAppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            textDoctorName = itemView.findViewById(R.id.textDoctorName);
            textSpecialty = itemView.findViewById(R.id.textSpecialty);
            textReason = itemView.findViewById(R.id.textReason);
            textDateTime = itemView.findViewById(R.id.textDateTime);
            textStatus = itemView.findViewById(R.id.textStatus);
        }
    }
}
