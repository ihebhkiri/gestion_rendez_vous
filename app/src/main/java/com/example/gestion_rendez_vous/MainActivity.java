package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

// Ecran d'accueil public : propose la connexion ou la creation d'un compte patient.
public class MainActivity extends AppCompatActivity {

    Button buttonLogin;
    Button buttonSignupPatient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Associe cette Activity au layout XML de la page d'accueil.
        setContentView(R.layout.activity_main);

        // Recuperation des boutons definis dans activity_main.xml.
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonSignupPatient = findViewById(R.id.buttonSignupPatient);

        // Intent permet d'ouvrir l'ecran de connexion.
        buttonLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // L'inscription directe est reservee aux patients.
        buttonSignupPatient.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignupPatientActivity.class);
            startActivity(intent);
        });


    }
}
