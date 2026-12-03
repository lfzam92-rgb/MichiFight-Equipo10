package com.equipo.michifight;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.DialogInterface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatallaActivity extends AppCompatActivity implements SensorEventListener {
    private static final int PROB_CRITICO = 15;      // % de golpe crítico
    private static final int PROB_HUIR = 70;         // % de escapar
    private static final int PROB_ESQUIVA = 30;      // % de esquiva (Michi Ninja)
    private static final int PROB_DOBLE_GOLPE = 30;  // % de doble golpe (Tigre)
    private static final int PAUSA_TURNO = 1600;     // ms entre turnos
    private static final int CURAS_POR_PELEA = 2;
    private static final float UMBRAL_SACUDIDA = 2.5f; // en G
    private static final long PAUSA_SACUDIDA = 1000;   // ms entre sacudidas

    // Vistas
    private TextView txtNombreRival, txtHpRival, txtDialogo, txtNombreJugador, txtHpJugador, txtEspecial;
    private ProgressBar barraVidaRival, barraVidaJugador;
    private ImageView imgRival, imgJugador;
    private Button btnAtacar, btnCurar, btnObjeto, btnHuir, btnContinuar;

    // Datos
    private MichiDBHelper db;
    private Gato gato;
    private Sonidos sonidos;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable escritor;

    // Estado del jugador
    private int vidaJugador;
    private int curasJugador = CURAS_POR_PELEA;
    private int bonusArma = 0;
    private int bonusFuerza = 0;
    private int bonusEscudo = 0;

    // Estado del rival
    private Rival rival;
    private String nombreRival;
    private int nivelRival, vidaRival, vidaMaxRival, ataqueRival, defensaRival;
    private int curasRival = 1;
    private boolean rivalFurioso = false;
    private int turnos = 0;

    // Tecnología del dispositivo
    private SensorManager sensorManager;
    private Sensor acelerometro;
    private Vibrator vibrator;
    private ObjectAnimator parpadeo;
    private long ultimaSacudida = 0;
    private boolean bufidoUsado = false;
    private boolean batallaTerminada = false;

    private final Runnable turnoRival = new Runnable() {
        @Override
        public void run() {
            ejecutarTurnoRival();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batalla);

        // 1. Vinculación de vistas
        txtNombreRival = findViewById(R.id.txtNombreRival);
        txtHpRival = findViewById(R.id.txtHpRival);
        txtDialogo = findViewById(R.id.txtDialogo);
        txtNombreJugador = findViewById(R.id.txtNombreJugador);
        txtHpJugador = findViewById(R.id.txtHpJugador);
        txtEspecial = findViewById(R.id.txtEspecial);
        barraVidaRival = findViewById(R.id.barraVidaRival);
        barraVidaJugador = findViewById(R.id.barraVidaJugador);
        imgRival = findViewById(R.id.imgRival);
        imgJugador = findViewById(R.id.imgJugador);
        btnAtacar = findViewById(R.id.btnAtacar);
        btnCurar = findViewById(R.id.btnCurar);
        btnObjeto = findViewById(R.id.btnObjeto);
        btnHuir = findViewById(R.id.btnHuir);
        btnContinuar = findViewById(R.id.btnContinuar);

        // 2. Cargar el gato del jugador desde SQLite
        sonidos = Sonidos.get(this);
        db = new MichiDBHelper(this);
        gato = db.obtenerGato();
        if (gato == null) {
            finish();
            return;
        }
        vidaJugador = gato.getVidaMax();
        FotoUtils.mostrar(imgJugador, gato.getFoto()); // foto de la cámara, si hay
        txtNombreJugador.setText(getString(R.string.nombre_nivel_formato,
                gato.getNombre(), gato.getNivel()));

        // 3. Preparar al rival
        generarRival();
        actualizarBarras();

        // 4. Mensaje inicial (aviso de peligro y arma equipada)
        String mensajeInicial = getString(R.string.msg_aparece, nombreRival);
        if (rival.getDificultad() == Rival.JEFE) {
            mensajeInicial += getString(R.string.msg_jefe);
        } else if (rival.getDificultad() == Rival.DIFICIL) {
            mensajeInicial += getString(R.string.msg_peligro);
        }
        Objeto arma = db.obtenerArmaEquipada();
        if (arma != null) {
            bonusArma = arma.getValor();
            mensajeInicial += getString(R.string.msg_arma, arma.getNombre(), bonusArma);
        }
        escribirTexto(mensajeInicial);

        // 5. Listeners
        btnAtacar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                atacar();
            }
        });
        btnCurar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                curar();
            }
        });
        btnObjeto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarObjetos();
            }
        });
        btnHuir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                huir();
            }
        });
        btnContinuar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sonidos.reproducir(R.raw.boton);
                finish();
            }
        });

        // 6. Acelerómetro y vibración
        configurarSensores();
    }

    // ==================== PREPARACIÓN ====================

    private void generarRival() {
        rival = Rival.elegir(gato.getNivel(), random);
        nombreRival = getString(rival.getNombreRes());

        // Nivel según dificultad: normal (-1 a +1), difícil (0 a +1), jefe (+1)
        int ajuste;
        switch (rival.getDificultad()) {
            case Rival.JEFE:
                ajuste = 1;
                break;
            case Rival.DIFICIL:
                ajuste = random.nextInt(2);
                break;
            default:
                ajuste = random.nextInt(3) - 1;
                break;
        }
        nivelRival = Math.max(1, gato.getNivel() + ajuste);

        vidaMaxRival = rival.getVidaBase() + nivelRival * 6 + random.nextInt(6);
        ataqueRival = rival.getAtaqueBase() + nivelRival + random.nextInt(3);
        defensaRival = rival.getDefensaBase() + nivelRival / 2;
        vidaRival = vidaMaxRival;

        // Apariencia: color del sprite, color del nombre y tamaño
        imgRival.setColorFilter(ContextCompat.getColor(this, rival.getColorRes()));
        txtNombreRival.setText(getString(R.string.nombre_nivel_formato, nombreRival, nivelRival));
        if (rival.getDificultad() == Rival.JEFE) {
            txtNombreRival.setTextColor(ContextCompat.getColor(this, R.color.rojo));
            imgRival.setScaleX(1.25f);
            imgRival.setScaleY(1.25f);
        } else if (rival.getDificultad() == Rival.DIFICIL) {
            txtNombreRival.setTextColor(ContextCompat.getColor(this, R.color.naranja));
        }
    }

    // ==================== ACCIONES DEL JUGADOR ====================

    private void atacar() {
        iniciarTurno();

        // Habilidad ESQUIVA del rival
        if (Rival.ESQUIVA.equals(rival.getHabilidad()) && random.nextInt(100) < PROB_ESQUIVA) {
            sonidos.reproducir(R.raw.esquiva);
            escribirTexto(getString(R.string.msg_esquiva, nombreRival));
            finDeTurnoJugador();
            return;
        }

        int danio = calcularDanio(ataqueJugador(), defensaRival);
        String mensaje;
        if (random.nextInt(100) < PROB_CRITICO) {
            danio *= 2;
            mensaje = getString(R.string.msg_critico, gato.getNombre(), danio);
            sonidos.reproducir(R.raw.critico);
        } else {
            mensaje = getString(R.string.msg_ataque, gato.getNombre(), danio);
            sonidos.reproducir(R.raw.golpe);
        }
        vidaRival = Math.max(0, vidaRival - danio);
        sacudir(imgRival);
        actualizarBarras();
        escribirTexto(mensaje);
        finDeTurnoJugador();
    }

    private void curar() {
        if (curasJugador == 0) {
            escribirTexto(getString(R.string.msg_sin_curas)); // no gasta el turno
            return;
        }
        iniciarTurno();
        curasJugador--;
        int vidaAntes = vidaJugador;
        vidaJugador = Math.min(gato.getVidaMax(), vidaJugador + gato.getVidaMax() / 4);
        sonidos.reproducir(R.raw.curar);
        actualizarBarras();
        escribirTexto(getString(R.string.msg_curar, gato.getNombre(),
                vidaJugador - vidaAntes, curasJugador));
        finDeTurnoJugador();
    }

    private void huir() {
        iniciarTurno();
        if (random.nextInt(100) < PROB_HUIR) {
            sonidos.reproducir(R.raw.esquiva);
            db.guardarBatalla(nombreRival, "HUIDA", turnos, 0);
            terminarBatalla(getString(R.string.msg_huir_ok));
        } else {
            escribirTexto(getString(R.string.msg_huir_falla));
            handler.postDelayed(turnoRival, PAUSA_TURNO);
        }
    }

    private void finDeTurnoJugador() {
        if (vidaRival == 0) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    ganar();
                }
            }, PAUSA_TURNO);
        } else {
            handler.postDelayed(turnoRival, PAUSA_TURNO);
        }
    }

    // ==================== TURNO DEL RIVAL ====================

    private void ejecutarTurnoRival() {
        String mensaje = "";

        // Habilidad FURIA: con menos de la mitad de vida, +3 de ataque (una vez)
        if (Rival.FURIA.equals(rival.getHabilidad()) && !rivalFurioso
                && vidaRival < vidaMaxRival / 2) {
            rivalFurioso = true;
            ataqueRival += 3;
            mensaje = getString(R.string.msg_furia, nombreRival);
        }

        boolean vidaBaja = vidaRival < vidaMaxRival * 3 / 10;
        if (vidaBaja && curasRival > 0 && random.nextBoolean()) {
            // Con poca vida, a veces se cura
            curasRival--;
            int vidaAntes = vidaRival;
            vidaRival = Math.min(vidaMaxRival, vidaRival + vidaMaxRival / 4);
            sonidos.reproducir(R.raw.curar);
            mensaje += getString(R.string.msg_rival_cura, nombreRival, vidaRival - vidaAntes);
        } else {
            int danio = calcularDanio(ataqueRival, defensaJugador());

            // Habilidad DOBLE GOLPE
            boolean doble = Rival.DOBLE_GOLPE.equals(rival.getHabilidad())
                    && random.nextInt(100) < PROB_DOBLE_GOLPE;
            if (doble) {
                danio += calcularDanio(ataqueRival, defensaJugador());
                mensaje += getString(R.string.msg_doble_golpe, nombreRival, danio);
            } else {
                mensaje += getString(R.string.msg_ataque_rival, nombreRival, danio);
            }
            vidaJugador = Math.max(0, vidaJugador - danio);

            // Habilidad VAMPIRO: se cura la mitad del daño causado
            if (Rival.VAMPIRO.equals(rival.getHabilidad())) {
                int vidaAntes = vidaRival;
                vidaRival = Math.min(vidaMaxRival, vidaRival + Math.max(1, danio / 2));
                mensaje += getString(R.string.msg_vampiro, vidaRival - vidaAntes);
            }

            sonidos.reproducir(R.raw.golpe);
            sacudir(imgJugador);
            vibrar(doble ? 300 : 150);
        }
        actualizarBarras();
        escribirTexto(mensaje);

        if (vidaJugador == 0) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    perder();
                }
            }, PAUSA_TURNO);
        } else {
            habilitarBotones(true);
        }
    }

    // ==================== FIN DE LA PELEA ====================

    private void ganar() {
        // Los rivales difíciles y el jefe dan más recompensa
        int monedas = (5 + nivelRival * 3 + random.nextInt(5)) * rival.getRecompensa() / 100;
        int xp = (8 + nivelRival * 4) * rival.getRecompensa() / 100;
        gato.setMonedas(gato.getMonedas() + monedas);
        gato.setExperiencia(gato.getExperiencia() + xp);
        String mensaje = getString(R.string.msg_victoria, gato.getNombre(), monedas, xp);

        boolean subioNivel = false;
        while (gato.getExperiencia() >= gato.getNivel() * 20) {
            gato.setExperiencia(gato.getExperiencia() - gato.getNivel() * 20);
            gato.setNivel(gato.getNivel() + 1);
            gato.setVidaMax(gato.getVidaMax() + 4);
            gato.setAtaque(gato.getAtaque() + 1);
            gato.setDefensa(gato.getDefensa() + 1);
            mensaje += getString(R.string.msg_subir_nivel, gato.getNivel());
            subioNivel = true;
        }

        sonidos.reproducir(R.raw.victoria);
        if (subioNivel) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    sonidos.reproducir(R.raw.moneda);
                }
            }, 900);
        }

        db.actualizarGato(gato);
        db.guardarBatalla(nombreRival, "VICTORIA", turnos, monedas);
        terminarBatalla(mensaje);
    }

    private void perder() {
        vibrar(600);
        sonidos.reproducir(R.raw.derrota);
        db.guardarBatalla(nombreRival, "DERROTA", turnos, 0);
        terminarBatalla(getString(R.string.msg_derrota, gato.getNombre()));
    }

    private void terminarBatalla(String mensaje) {
        batallaTerminada = true;
        if (parpadeo != null) {
            parpadeo.cancel();
        }
        txtEspecial.setVisibility(View.GONE);

        escribirTexto(mensaje);
        btnAtacar.setVisibility(View.GONE);
        btnCurar.setVisibility(View.GONE);
        btnObjeto.setVisibility(View.GONE);
        btnHuir.setVisibility(View.GONE);
        btnContinuar.setVisibility(View.VISIBLE);
    }

    // ==================== OBJETOS ====================

    private void mostrarObjetos() {
        final List<Objeto> pociones = db.obtenerPocionesDisponibles();
        if (pociones.isEmpty()) {
            escribirTexto(getString(R.string.msg_sin_objetos));
            return;
        }

        List<String> textos = new ArrayList<>();
        for (Objeto p : pociones) {
            textos.add(getString(R.string.item_dialogo_formato, p.getNombre(), p.getCantidad()));
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, R.layout.item_dialogo, textos);

        new AlertDialog.Builder(this, R.style.DialogoPixel)
                .setTitle(R.string.titulo_dialogo_objetos)
                .setAdapter(adaptador, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int posicion) {
                        usarObjeto(pociones.get(posicion));
                    }
                })
                .setNegativeButton(R.string.btn_cerrar, null)
                .show();
    }

    private void usarObjeto(Objeto objeto) {
        iniciarTurno();
        db.usarObjeto(objeto.getId());
        sonidos.reproducir(R.raw.curar);

        String mensaje;
        switch (objeto.getEfecto()) {
            case Objeto.CURAR:
                int vidaAntes = vidaJugador;
                vidaJugador = Math.min(gato.getVidaMax(), vidaJugador + objeto.getValor());
                mensaje = getString(R.string.msg_objeto_curar, gato.getNombre(),
                        objeto.getNombre(), vidaJugador - vidaAntes);
                break;
            case Objeto.FUERZA:
                bonusFuerza += objeto.getValor();
                mensaje = getString(R.string.msg_objeto_fuerza, gato.getNombre(),
                        objeto.getNombre(), objeto.getValor());
                break;
            default: // ESCUDO
                bonusEscudo += objeto.getValor();
                mensaje = getString(R.string.msg_objeto_escudo, gato.getNombre(),
                        objeto.getNombre(), objeto.getValor());
                break;
        }
        actualizarBarras();
        escribirTexto(mensaje);
        finDeTurnoJugador();
    }

    private int ataqueJugador() {
        return gato.getAtaque() + bonusArma + bonusFuerza;
    }

    private int defensaJugador() {
        return gato.getDefensa() + bonusEscudo;
    }

    // ==================== SENSORES Y VIBRACIÓN ====================

    private void configurarSensores() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
            vibrator = vm.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        }

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (acelerometro == null) {
            txtEspecial.setText(R.string.especial_sin_sensor);
        }

        parpadeo = ObjectAnimator.ofFloat(txtEspecial, "alpha", 1f, 0.2f);
        parpadeo.setDuration(600);
        parpadeo.setRepeatCount(ValueAnimator.INFINITE);
        parpadeo.setRepeatMode(ValueAnimator.REVERSE);
        parpadeo.start();

        txtEspecial.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (puedeBufar()) {
                    bufido();
                }
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }
        float gX = event.values[0] / SensorManager.GRAVITY_EARTH;
        float gY = event.values[1] / SensorManager.GRAVITY_EARTH;
        float gZ = event.values[2] / SensorManager.GRAVITY_EARTH;
        double fuerzaG = Math.sqrt(gX * gX + gY * gY + gZ * gZ);

        long ahora = SystemClock.elapsedRealtime();
        if (fuerzaG > UMBRAL_SACUDIDA && ahora - ultimaSacudida > PAUSA_SACUDIDA) {
            ultimaSacudida = ahora;
            if (puedeBufar()) {
                bufido();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No se necesita
    }

    private boolean puedeBufar() {
        return !bufidoUsado && !batallaTerminada && btnAtacar.isEnabled();
    }

    // Ataque especial: doble de ataque, ignora defensa y no se puede esquivar
    private void bufido() {
        bufidoUsado = true;
        iniciarTurno();

        int danio = ataqueJugador() * 2 + random.nextInt(5);
        vidaRival = Math.max(0, vidaRival - danio);

        sonidos.reproducir(R.raw.bufido);
        sacudir(imgRival);
        vibrar(400);
        actualizarBarras();
        escribirTexto(getString(R.string.msg_bufido, gato.getNombre(), danio));

        parpadeo.cancel();
        txtEspecial.setAlpha(1f);
        txtEspecial.setText(R.string.especial_usado);
        txtEspecial.setTextColor(ContextCompat.getColor(this, R.color.gris));

        finDeTurnoJugador();
    }

    private void vibrar(long milisegundos) {
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(milisegundos,
                    VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(milisegundos);
        }
    }

    // ==================== UTILIDADES ====================

    private int calcularDanio(int ataque, int defensa) {
        return Math.max(1, ataque + random.nextInt(4) - defensa);
    }

    private void iniciarTurno() {
        turnos++;
        habilitarBotones(false);
    }

    private void habilitarBotones(boolean habilitar) {
        Button[] botones = {btnAtacar, btnCurar, btnObjeto, btnHuir};
        for (Button boton : botones) {
            boton.setEnabled(habilitar);
            boton.setAlpha(habilitar ? 1f : 0.4f);
        }
    }

    private void actualizarBarras() {
        barraVidaRival.setMax(vidaMaxRival);
        barraVidaRival.setProgress(vidaRival);
        txtHpRival.setText(getString(R.string.hp_formato, vidaRival, vidaMaxRival));

        barraVidaJugador.setMax(gato.getVidaMax());
        barraVidaJugador.setProgress(vidaJugador);
        txtHpJugador.setText(getString(R.string.hp_formato, vidaJugador, gato.getVidaMax()));
    }

    private void sacudir(View vista) {
        ObjectAnimator.ofFloat(vista, "translationX", 0f, 25f, -25f, 15f, -15f, 0f)
                .setDuration(350)
                .start();
    }

    // Máquina de escribir con "blip" cada 3 letras, estilo Undertale
    private void escribirTexto(final String texto) {
        if (escritor != null) {
            handler.removeCallbacks(escritor);
        }
        escritor = new Runnable() {
            private int indice = 0;

            @Override
            public void run() {
                indice++;
                txtDialogo.setText(texto.substring(0, indice));
                char letra = texto.charAt(indice - 1);
                if (indice % 3 == 0 && letra != ' ' && letra != '\n') {
                    sonidos.reproducir(R.raw.texto, 0.4f);
                }
                if (indice < texto.length()) {
                    handler.postDelayed(this, 25);
                }
            }
        };
        handler.post(escritor);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}