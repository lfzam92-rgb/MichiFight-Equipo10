package com.equipo.michifight;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HistorialActivity extends AppCompatActivity {
    private TextView txtEstadisticas, txtVacio;
    private ListView lvwBatallas;
    private Button btnBorrar, btnRegresarHistorial;

    private MichiDBHelper db;
    private List<Batalla> batallas;
    private BatallaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        // 1. Vinculación de vistas
        txtEstadisticas = findViewById(R.id.txtEstadisticas);
        txtVacio = findViewById(R.id.txtVacio);
        lvwBatallas = findViewById(R.id.lvwBatallas);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnRegresarHistorial = findViewById(R.id.btnRegresarHistorial);

        // 2. Cargar batallas desde SQLite
        db = new MichiDBHelper(this);
        batallas = db.obtenerBatallas();
        adapter = new BatallaAdapter(this, batallas);
        lvwBatallas.setAdapter(adapter);
        lvwBatallas.setEmptyView(txtVacio); // si la lista está vacía, muestra el mensaje

        // 3. Calcular estadísticas
        actualizarEstadisticas();

        // 4. Borrar historial (con confirmación)
        btnBorrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmarBorrado();
            }
        });

        // 5. Regresar al menú
        btnRegresarHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void actualizarEstadisticas() {
        int victorias = db.contarResultado(Batalla.VICTORIA);
        int derrotas = db.contarResultado(Batalla.DERROTA);
        int huidas = db.contarResultado(Batalla.HUIDA);
        int total = victorias + derrotas + huidas;
        int efectividad = (total == 0) ? 0 : (victorias * 100 / total);

        txtEstadisticas.setText(getString(R.string.estadisticas_formato,
                victorias, derrotas, huidas, efectividad, db.totalMonedasGanadas()));
    }

    private void confirmarBorrado() {
        if (batallas.isEmpty()) {
            return; // no hay nada que borrar
        }
        new AlertDialog.Builder(this, R.style.DialogoPixel)
                .setTitle(R.string.confirmar_borrar_titulo)
                .setMessage(R.string.confirmar_borrar_msg)
                .setPositiveButton(R.string.btn_borrar, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.borrarHistorial();
                        batallas.clear();
                        adapter.notifyDataSetChanged();
                        actualizarEstadisticas();
                        Toast.makeText(HistorialActivity.this,
                                R.string.toast_historial_borrado, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cerrar, null)
                .show();
    }
}