package com.equipo.michifight;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.SparseIntArray;

// Carga los efectos de sonido una sola vez y los reproduce sin retraso
public class Sonidos {
    private static Sonidos instancia;

    private static final int[] EFECTOS = {
            R.raw.texto, R.raw.boton, R.raw.golpe, R.raw.critico, R.raw.esquiva,
            R.raw.curar, R.raw.bufido, R.raw.moneda, R.raw.victoria, R.raw.derrota
    };

    private final SoundPool soundPool;
    private final SparseIntArray cargados = new SparseIntArray(); // recurso -> id en SoundPool

    private Sonidos(Context context) {
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(atributos)
                .build();
        for (int efecto : EFECTOS) {
            cargados.put(efecto, soundPool.load(context, efecto, 1));
        }
    }

    // Una sola instancia para toda la app (así no se cargan los sonidos en cada pantalla)
    public static synchronized Sonidos get(Context context) {
        if (instancia == null) {
            instancia = new Sonidos(context.getApplicationContext());
        }
        return instancia;
    }

    public void reproducir(int recurso) {
        reproducir(recurso, 1f);
    }

    public void reproducir(int recurso, float volumen) {
        int id = cargados.get(recurso, 0);
        if (id != 0) {
            soundPool.play(id, volumen, volumen, 1, 0, 1f);
        }
    }
}