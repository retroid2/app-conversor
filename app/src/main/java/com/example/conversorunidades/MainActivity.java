package com.example.conversorunidades;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText edtValor;
    private RadioGroup rgConversiones;
    private RadioButton rbMetrosKm, rbKmMetros, rbGramosKg, rbKgGramos, rbCelsiusF, rbFahrenheitC;
    private CheckBox chkGuardarAuto;
    private TextView txtResultado;
    private ListView listHistorial;
    private Button btnCalcular, btnBorrar, btnGuardar, btnMostrar;

    private ArrayAdapter<String> historialAdapter;
    private ArrayList<String> historial = new ArrayList<>();

    private static final String PREFS_NAME = "conversor_prefs";
    private static final String KEY_ULTIMA_CONVERSION = "ultima_conversion";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtValor = findViewById(R.id.edtValor);
        rgConversiones = findViewById(R.id.rgConversiones);
        rbMetrosKm = findViewById(R.id.rbMetrosKm);
        rbKmMetros = findViewById(R.id.rbKmMetros);
        rbGramosKg = findViewById(R.id.rbGramosKg);
        rbKgGramos = findViewById(R.id.rbKgGramos);
        rbCelsiusF = findViewById(R.id.rbCelsiusF);
        rbFahrenheitC = findViewById(R.id.rbFahrenheitC);
        chkGuardarAuto = findViewById(R.id.chkGuardarAuto);
        txtResultado = findViewById(R.id.txtResultado);
        listHistorial = findViewById(R.id.listHistorial);
        btnCalcular = findViewById(R.id.btnCalcular);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnMostrar = findViewById(R.id.btnMostrar);

        historialAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, historial);
        listHistorial.setAdapter(historialAdapter);

        btnCalcular.setOnClickListener(v -> calcularConversion());
        btnBorrar.setOnClickListener(v -> borrarCampos());
        btnGuardar.setOnClickListener(v -> guardarUltimaConversion());
        btnMostrar.setOnClickListener(v -> mostrarUltimaConversion());
    }

    private void calcularConversion() {
        String textoValor = edtValor.getText().toString().trim();

        if (textoValor.isEmpty()) {
            edtValor.setError("Introduce un valor numérico");
            Toast.makeText(this, "El campo no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(textoValor);
        } catch (NumberFormatException e) {
            edtValor.setError("Formato no válido");
            Toast.makeText(this,
                    "Introduce solo números (puede llevar decimales)",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int conversionSeleccionada = rgConversiones.getCheckedRadioButtonId();
        if (conversionSeleccionada == -1) {
            Toast.makeText(this, "Selecciona un tipo de conversión", Toast.LENGTH_SHORT).show();
            return;
        }

        double resultado;
        String descripcion;

        switch (conversionSeleccionada) {
            case R.id.rbMetrosKm:
                resultado = valor / 1000.0;
                descripcion = String.format("%.2f m = %.2f km", valor, resultado);
                break;

            case R.id.rbKmMetros:
                resultado = valor * 1000.0;
                descripcion = String.format("%.2f km = %.2f m", valor, resultado);
                break;

            case R.id.rbGramosKg:
                resultado = valor / 1000.0;
                descripcion = String.format("%.2f g = %.2f kg", valor, resultado);
                break;

            case R.id.rbKgGramos:
                resultado = valor * 1000.0;
                descripcion = String.format("%.2f kg = %.2f g", valor, resultado);
                break;

            case R.id.rbCelsiusF:
                resultado = valor * 9.0 / 5.0 + 32.0;
                descripcion = String.format("%.2f °C = %.2f °F", valor, resultado);
                break;

            case R.id.rbFahrenheitC:
                resultado = (valor - 32.0) * 5.0 / 9.0;
                descripcion = String.format("%.2f °F = %.2f °C", valor, resultado);
                break;

            default:
                Toast.makeText(this, "Error al seleccionar conversión", Toast.LENGTH_SHORT).show();
                return;
        }

        String textoResultado = "Resultado: " + descripcion;
        txtResultado.setText(textoResultado);

        historial.add(descripcion);
        historialAdapter.notifyDataSetChanged();

        if (chkGuardarAuto.isChecked()) {
            guardarEnSharedPreferences(textoResultado);
        }
    }

    private void borrarCampos() {
        edtValor.setText("");
        rgConversiones.clearCheck();
        txtResultado.setText("Resultado:");
    }

    private void guardarUltimaConversion() {
        String texto = txtResultado.getText().toString();
        if (texto.equals("Resultado:") || texto.trim().isEmpty()) {
            Toast.makeText(this, "No hay resultado para guardar", Toast.LENGTH_SHORT).show();
        } else {
            guardarEnSharedPreferences(texto);
            Toast.makeText(this, "Conversión guardada", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarUltimaConversion() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String ultima = prefs.getString(KEY_ULTIMA_CONVERSION, null);
        if (ultima == null) {
            Toast.makeText(this, "No hay conversiones guardadas", Toast.LENGTH_SHORT).show();
        } else {
            txtResultado.setText(ultima);
            Toast.makeText(this, "Mostrando la última conversión guardada", Toast.LENGTH_SHORT).show();
        }
    }

    private void guardarEnSharedPreferences(String texto) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_ULTIMA_CONVERSION, texto).apply();
    }
}
