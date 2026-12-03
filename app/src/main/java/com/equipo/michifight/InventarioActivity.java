package com.equipo.michifight;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class InventarioActivity extends AppCompatActivity {
    private TextView txtMonedas;
    private ListView lvwObjetos;
    private Button btnRegresar;

    private MichiDBHelper db;
    private Gato gato;
    private List<Objeto> objetos;
    private ObjetoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario);

        // 1. Vinculación de vistas
        txtMonedas = findViewById(R.id.txtMonedas);
        lvwObjetos = findViewById(R.id.lvwObjetos);
        btnRegresar = findViewById(R.id.btnRegresar);

        // 2. Cargar datos desde SQLite
        db = new MichiDBHelper(this);
        gato = db.obtenerGato();
        if (gato == null) {
            finish();
            return;
        }
        objetos = db.obtenerObjetos();
        actualizarMonedas();

        // 3. Adaptador con la acción de cada botón (comprar o equipar)
        adapter = new ObjetoAdapter(this, objetos, new ObjetoAdapter.OnAccionListener() {
            @Override
            public void onAccion(Objeto objeto) {
                if (objeto.esArma() && objeto.getCantidad() > 0) {
                    equiparODesequipar(objeto);
                } else {
                    comprar(objeto);
                }
                actualizarMonedas();
                adapter.notifyDataSetChanged();
            }
        });
        lvwObjetos.setAdapter(adapter);

        // 4. Regresar al menú
        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void comprar(Objeto objeto) {
        if (db.comprarObjeto(objeto, gato)) {
            Sonidos.get(this).reproducir(R.raw.moneda);
            Toast.makeText(this, getString(R.string.toast_comprado, objeto.getNombre()),
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.toast_sin_monedas, Toast.LENGTH_SHORT).show();
        }
    }

    private void equiparODesequipar(Objeto arma) {
        boolean equipar = !arma.isEquipado();
        db.equiparArma(arma.getId(), equipar);

        // Reflejar el cambio en la lista (solo una arma equipada a la vez)
        for (Objeto o : objetos) {
            if (o.esArma()) {
                o.setEquipado(false);
            }
        }
        arma.setEquipado(equipar);

        int mensaje = equipar ? R.string.toast_equipada : R.string.toast_desequipada;
        Toast.makeText(this, getString(mensaje, arma.getNombre()), Toast.LENGTH_SHORT).show();
    }

    private void actualizarMonedas() {
        txtMonedas.setText(getString(R.string.monedas_formato, gato.getMonedas()));
    }
}