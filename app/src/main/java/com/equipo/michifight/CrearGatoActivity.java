package com.equipo.michifight;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CrearGatoActivity extends AppCompatActivity {
    private EditText edtNombreGato;
    private RadioGroup rgpClase;
    private TextView txtStats;
    private Button btnCancelar, btnGuardar;
    private MichiDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_gato);

        // 1. Vinculación de vistas
        edtNombreGato = findViewById(R.id.edtNombreGato);
        rgpClase = findViewById(R.id.rgpClase);
        txtStats = findViewById(R.id.txtStats);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnGuardar = findViewById(R.id.btnGuardar);
        db = new MichiDBHelper(this);

        // 2. Mostrar stats de la clase seleccionada al inicio y al cambiar
        mostrarStats();
        rgpClase.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                mostrarStats();
            }
        });

        // 3. Cancelar: regresar al menú
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        // 4. Guardar el gato en SQLite
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nombre = edtNombreGato.getText().toString().trim();
                if (nombre.isEmpty()) {
                    edtNombreGato.setError(getString(R.string.error_nombre));
                    return;
                }
                Gato gato = Gato.crearSegunClase(nombre, obtenerClaseSeleccionada());
                db.guardarGato(gato);

                Toast.makeText(CrearGatoActivity.this,
                        getString(R.string.gato_guardado, nombre),
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    // Lee el tag del RadioButton seleccionado (CALLEJERO, GORDO o SIAMES)
    private String obtenerClaseSeleccionada() {
        RadioButton rbtSeleccionado = findViewById(rgpClase.getCheckedRadioButtonId());
        if (rbtSeleccionado != null && rbtSeleccionado.getTag() != null) {
            return rbtSeleccionado.getTag().toString();
        }
        return Gato.CALLEJERO;
    }

    // Muestra una vista previa de las estadísticas de la clase
    private void mostrarStats() {
        Gato vistaPrevia = Gato.crearSegunClase("", obtenerClaseSeleccionada());
        txtStats.setText(getString(R.string.stats_formato,
                vistaPrevia.getVidaMax(),
                vistaPrevia.getAtaque(),
                vistaPrevia.getDefensa()));
    }
}