/*
 * Michi Fight - Programacion de Dispositivos Moviles
 * Integrantes:
 *   - Leonardo Fabricio Zamora Medina
 *   - Angel Carrillo Gaby
 */
package com.equipo.michifight;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private TextView txtTitulo, txtBienvenida;
    private Button btnJugar, btnMiGato, btnInventario, btnHistorial;
    private MichiDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Vinculacion de vistas
        txtTitulo = findViewById(R.id.txtTitulo);
        txtBienvenida = findViewById(R.id.txtBienvenida);
        btnJugar = findViewById(R.id.btnJugar);
        btnMiGato = findViewById(R.id.btnMiGato);
        btnInventario = findViewById(R.id.btnInventario);
        btnHistorial = findViewById(R.id.btnHistorial);
        db = new MichiDBHelper(this);

        // 2. Titulo arcoiris
        pintarTituloArcoiris(txtTitulo);

        // 3. JUGAR: si no hay gato, primero hay que crearlo
        btnJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Sonidos.get(MainActivity.this).reproducir(R.raw.boton);
                if (db.obtenerGato() == null) {
                    abrirCrearGato();
                } else {
                    startActivity(new Intent(MainActivity.this, BatallaActivity.class));
                }
            }
        });

        // 4. MI GATO: crear si no existe, o mostrar sus datos
        btnMiGato.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Sonidos.get(MainActivity.this).reproducir(R.raw.boton);
                if (db.obtenerGato() == null) {
                    abrirCrearGato();
                } else {
                    startActivity(new Intent(MainActivity.this, PerfilActivity.class));
                }
            }
        });

        // 5. Pantallas que haremos despues
        btnInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Sonidos.get(MainActivity.this).reproducir(R.raw.boton);
                if (db.obtenerGato() == null) {
                    abrirCrearGato();
                } else {
                    startActivity(new Intent(MainActivity.this, InventarioActivity.class));
                }
            }
        });

        btnHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Sonidos.get(MainActivity.this).reproducir(R.raw.boton);
                startActivity(new Intent(MainActivity.this, HistorialActivity.class));
            }
        });
    }

    // Se ejecuta cada vez que regresamos al menu, para refrescar el saludo
    @Override
    protected void onResume() {
        super.onResume();
        Gato gato = db.obtenerGato();
        if (gato == null) {
            txtBienvenida.setText(R.string.bienvenida_sin_gato);
        } else {
            txtBienvenida.setText(getString(R.string.bienvenida_formato,
                    gato.getNombre(), gato.getNivel()));
        }
    }

    private void abrirCrearGato() {
        Intent intent = new Intent(MainActivity.this, CrearGatoActivity.class);
        startActivity(intent);
    }

    private void mostrarProximamente() {
        Toast.makeText(this, R.string.proximamente, Toast.LENGTH_SHORT).show();
    }

    // Colorea cada letra del texto con un color distinto del arcoíris
    private void pintarTituloArcoiris(TextView txt) {
        String texto = txt.getText().toString();
        int[] colores = {R.color.rojo, R.color.naranja, R.color.amarillo,
                R.color.verde, R.color.azul, R.color.morado};

        SpannableString span = new SpannableString(texto);
        int indiceColor = 0;
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (letra == ' ' || letra == '\n') {
                continue;
            }
            int color = ContextCompat.getColor(this, colores[indiceColor % colores.length]);
            span.setSpan(new ForegroundColorSpan(color), i, i + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            indiceColor++;
        }
        txt.setText(span);
    }
}