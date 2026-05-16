package com.example.gestion_rendez_vous;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

// Adapter qui affiche les rendez-vous recus par le docteur.
public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    public interface OnAppointmentActionListener {
        void onAccept(Appointment appointment);

        void onRefuse(Appointment appointment);
    }

    private final List<Appointment> appointments;
    private final OnAppointmentActionListener listener;

    public AppointmentAdapter(List<Appointment> appointments, OnAppointmentActionListener listener) {
        this.appointments = appointments;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment_docteur, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);

        holder.textPatientName.setText(appointment.getPatientName());
        holder.textReason.setText("Motif : " + appointment.getReason());
        holder.textDateTime.setText(appointment.getDate() + " a " + appointment.getTime());
        holder.textSpecialty.setText(appointment.getSpecialty());
        holder.textStatus.setText("Statut : " + getStatusLabel(appointment.getStatus()));

        boolean isPending = "pending".equals(appointment.getStatus());
        holder.buttonAccept.setEnabled(isPending);
        holder.buttonRefuse.setEnabled(isPending);

        holder.buttonAccept.setOnClickListener(view -> listener.onAccept(appointment));
        holder.buttonRefuse.setOnClickListener(view -> listener.onRefuse(appointment));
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

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {

        private final TextView textPatientName;
        private final TextView textReason;
        private final TextView textDateTime;
        private final TextView textSpecialty;
        private final TextView textStatus;
        private final MaterialButton buttonAccept;
        private final MaterialButton buttonRefuse;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            textPatientName = itemView.findViewById(R.id.textPatientName);
            textReason = itemView.findViewById(R.id.textReason);
            textDateTime = itemView.findViewById(R.id.textDateTime);
            textSpecialty = itemView.findViewById(R.id.textSpecialty);
            textStatus = itemView.findViewById(R.id.textStatus);
            buttonAccept = itemView.findViewById(R.id.buttonAccept);
            buttonRefuse = itemView.findViewById(R.id.buttonRefuse);
        }
    }
}
