package com.equipo.michifight;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class PerfilActivity extends AppCompatActivity {
    private ImageView imgFoto;
    private TextView txtDatosGato;
    private Button btnFoto, btnNuevoGato, btnRegresarPerfil;

    private MichiDBHelper db;
    private Gato gato;
    private ActivityResultLauncher<Void> camaraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // 1. Vinculación de vistas
        imgFoto = findViewById(R.id.imgFoto);
        txtDatosGato = findViewById(R.id.txtDatosGato);
        btnFoto = findViewById(R.id.btnFoto);
        btnNuevoGato = findViewById(R.id.btnNuevoGato);
        btnRegresarPerfil = findViewById(R.id.btnRegresarPerfil);
        db = new MichiDBHelper(this);

        // 2. Registro del launcher de la cámara (regresa un Bitmap)
        camaraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                new ActivityResultCallback<Bitmap>() {
                    @Override
                    public void onActivityResult(Bitmap foto) {
                        if (foto != null) { // null = el usuario canceló
                            procesarFoto(foto);
                        }
                    }
                }
        );

        // 3. Tomar foto
        btnFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    camaraLauncher.launch(null);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(PerfilActivity.this, R.string.toast_sin_camara,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 4. Mantener presionada la foto para quitarla
        imgFoto.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (gato.getFoto() != null) {
                    FotoUtils.borrar(gato.getFoto());
                    gato.setFoto(null);
                    db.actualizarGato(gato);
                    imgFoto.setImageResource(R.drawable.gato_pixel);
                    Toast.makeText(PerfilActivity.this, R.string.toast_foto_quitada,
                            Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        // 5. Nuevo michi (con confirmación)
        btnNuevoGato.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmarNuevoGato();
            }
        });

        // 6. Regresar
        btnRegresarPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    // Se recargan los datos cada vez que la pantalla se muestra
    @Override
    protected void onResume() {
        super.onResume();
        gato = db.obtenerGato();
        if (gato == null) {
            finish();
            return;
        }
        mostrarDatos();
        if (!FotoUtils.mostrar(imgFoto, gato.getFoto())) {
            imgFoto.setImageResource(R.drawable.gato_pixel);
        }
    }

    // Pixela la foto, la guarda en un archivo y registra la ruta en SQLite
    private void procesarFoto(Bitmap foto) {
        Bitmap pixelada = FotoUtils.pixelar(foto);
        String ruta = FotoUtils.guardar(this, pixelada);
        if (ruta != null) {
            gato.setFoto(ruta);
            db.actualizarGato(gato);
            FotoUtils.mostrar(imgFoto, ruta);
            Toast.makeText(this, R.string.toast_foto_guardada, Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDatos() {
        Objeto arma = db.obtenerArmaEquipada();
        String nombreArma = (arma != null) ? arma.getNombre() : getString(R.string.sin_arma);

        txtDatosGato.setText(getString(R.string.perfil_formato,
                gato.getNombre(),
                gato.getClase(),
                gato.getNivel(),
                gato.getExperiencia(),
                gato.getNivel() * 20, // XP necesaria para el siguiente nivel
                gato.getVidaMax(),
                gato.getAtaque(),
                gato.getDefensa(),
                gato.getMonedas(),
                nombreArma));
    }

    private void confirmarNuevoGato() {
        new AlertDialog.Builder(this, R.style.DialogoPixel)
                .setTitle(R.string.confirmar_nuevo_titulo)
                .setMessage(R.string.confirmar_nuevo_msg)
                .setPositiveButton(R.string.btn_si, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivity(new Intent(PerfilActivity.this, CrearGatoActivity.class));
                    }
                })
                .setNegativeButton(R.string.btn_cerrar, null)
                .show();
    }
}