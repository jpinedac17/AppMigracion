package com.example.ejercicio2;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private Button btnScanFingerprint;
    private LinearLayout layoutForm;
    private EditText etNombreCompleto, etNacionalidad, etTelefono;
    private RadioGroup rgSexo;
    private RadioButton rbMasculino, rbFemenino;
    private Button btnEnviar;
    private TextView tvResumen;

    private long startTime;
    private boolean timerStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupEventListeners();
    }

    private void initializeViews() {
        btnScanFingerprint = findViewById(R.id.btnScanFingerprint);
        layoutForm = findViewById(R.id.layoutForm);
        etNombreCompleto = findViewById(R.id.etNombreCompleto);
        etNacionalidad = findViewById(R.id.etNacionalidad);
        etTelefono = findViewById(R.id.etTelefono);
        rgSexo = findViewById(R.id.rgSexo);
        rbMasculino = findViewById(R.id.rbMasculino);
        rbFemenino = findViewById(R.id.rbFemenino);
        btnEnviar = findViewById(R.id.btnEnviar);
        tvResumen = findViewById(R.id.tvResumen);
    }

    private void setupEventListeners() {
        btnScanFingerprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
                simulateFingerprint();
            }
        });

        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    submitForm();
                }
            }
        });
    }

    private void startTimer() {
        startTime = SystemClock.elapsedRealtime();
        timerStarted = true;
    }

    private void simulateFingerprint() {
        Toast.makeText(this, "Escaneando huella digital...", Toast.LENGTH_SHORT).show();

        // Simular un pequeño delay para el escaneo
        btnScanFingerprint.postDelayed(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, "Huella escaneada exitosamente", Toast.LENGTH_SHORT).show();
                showForm();
            }
        }, 1500);
    }

    private void showForm() {
        btnScanFingerprint.setVisibility(View.GONE);
        layoutForm.setVisibility(View.VISIBLE);
    }

    private boolean validateForm() {
        String nombre = etNombreCompleto.getText().toString().trim();
        String nacionalidad = etNacionalidad.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        int selectedSexoId = rgSexo.getCheckedRadioButtonId();

        // Validar campos vacíos
        if (nombre.isEmpty()) {
            etNombreCompleto.setError("El nombre es obligatorio");
            etNombreCompleto.requestFocus();
            return false;
        }

        if (nacionalidad.isEmpty()) {
            etNacionalidad.setError("La nacionalidad es obligatoria");
            etNacionalidad.requestFocus();
            return false;
        }

        if (telefono.isEmpty()) {
            etTelefono.setError("El teléfono es obligatorio");
            etTelefono.requestFocus();
            return false;
        }

        if (selectedSexoId == -1) {
            Toast.makeText(this, "Debe seleccionar el sexo", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validar que el teléfono sea solo números
        if (!telefono.matches("\\d+")) {
            etTelefono.setError("El teléfono debe contener solo números");
            etTelefono.requestFocus();
            return false;
        }

        // Validar nacionalidad restringida
        if (nacionalidad.equalsIgnoreCase("Guatemala") ||
            nacionalidad.equalsIgnoreCase("Guatemalteca") ||
            nacionalidad.equalsIgnoreCase("USA") ||
            nacionalidad.equalsIgnoreCase("Estadounidense")) {
            etNacionalidad.setError("No se permite esta nacionalidad");
            etNacionalidad.requestFocus();
            Toast.makeText(this, "Las nacionalidades Guatemala y USA no están permitidas", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }

    private void submitForm() {
        if (!timerStarted) {
            Toast.makeText(this, "Error: No se detectó el inicio del cronómetro", Toast.LENGTH_SHORT).show();
            return;
        }

        // Detener cronómetro
        long endTime = SystemClock.elapsedRealtime();
        long totalTimeInMillis = endTime - startTime;
        long totalTimeInSeconds = totalTimeInMillis / 1000;

        // Obtener datos del formulario
        String nombre = etNombreCompleto.getText().toString().trim();
        String nacionalidad = etNacionalidad.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        RadioButton selectedRadioButton = findViewById(rgSexo.getCheckedRadioButtonId());
        String sexo = selectedRadioButton.getText().toString();

        // Crear resumen
        String resumen = "=== RESUMEN DE SOLICITUD ===\n\n" +
                "Nombre Completo: " + nombre + "\n" +
                "Nacionalidad: " + nacionalidad + "\n" +
                "Teléfono: " + telefono + "\n" +
                "Sexo: " + sexo + "\n\n" +
                "Tiempo total de consulta: " + totalTimeInSeconds + " segundos\n\n" +
                "Solicitud enviada exitosamente.";

        // Mostrar resumen
        tvResumen.setText(resumen);
        tvResumen.setVisibility(View.VISIBLE);

        // Ocultar formulario
        layoutForm.setVisibility(View.GONE);

        Toast.makeText(this, "Formulario enviado exitosamente", Toast.LENGTH_LONG).show();
    }
}