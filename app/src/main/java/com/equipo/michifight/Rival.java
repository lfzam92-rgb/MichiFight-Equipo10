package com.equipo.michifight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Rival {
    // Habilidades
    public static final String NINGUNA = "NINGUNA";
    public static final String ESQUIVA = "ESQUIVA";
    public static final String VAMPIRO = "VAMPIRO";
    public static final String DOBLE_GOLPE = "DOBLE_GOLPE";
    public static final String FURIA = "FURIA";

    // Dificultades
    public static final int NORMAL = 1;
    public static final int DIFICIL = 2;
    public static final int JEFE = 3;

    private final int nombreRes;   // id del string con el nombre
    private final int colorRes;    // color del sprite
    private final int vidaBase, ataqueBase, defensaBase;
    private final String habilidad;
    private final int dificultad;
    private final int nivelMinimo; // nivel del jugador a partir del cual aparece

    public Rival(int nombreRes, int colorRes, int vidaBase, int ataqueBase, int defensaBase,
                 String habilidad, int dificultad, int nivelMinimo) {
        this.nombreRes = nombreRes;
        this.colorRes = colorRes;
        this.vidaBase = vidaBase;
        this.ataqueBase = ataqueBase;
        this.defensaBase = defensaBase;
        this.habilidad = habilidad;
        this.dificultad = dificultad;
        this.nivelMinimo = nivelMinimo;
    }

    // Catálogo de todos los rivales del juego
    public static List<Rival> catalogo() {
        List<Rival> lista = new ArrayList<>();
        lista.add(new Rival(R.string.rival_tuerto, R.color.gris, 20, 4, 1, NINGUNA, NORMAL, 1));
        lista.add(new Rival(R.string.rival_naranja, R.color.naranja, 18, 5, 1, NINGUNA, NORMAL, 1));
        lista.add(new Rival(R.string.rival_ninja, R.color.morado, 16, 5, 1, ESQUIVA, NORMAL, 1));
        lista.add(new Rival(R.string.rival_bigotes, R.color.blanco, 24, 3, 3, NINGUNA, NORMAL, 1));
        lista.add(new Rival(R.string.rival_fantasma, R.color.azul, 20, 5, 1, VAMPIRO, DIFICIL, 2));
        lista.add(new Rival(R.string.rival_sumo, R.color.verde, 34, 5, 3, NINGUNA, DIFICIL, 2));
        lista.add(new Rival(R.string.rival_tigre, R.color.rojo, 24, 6, 2, DOBLE_GOLPE, DIFICIL, 3));
        lista.add(new Rival(R.string.rival_rey, R.color.amarillo, 36, 7, 3, FURIA, JEFE, 4));
        return lista;
    }

    // Elige un rival al azar entre los disponibles para el nivel del jugador.
    // Los normales salen más seguido (peso 6) que los difíciles y el jefe (peso 3).
    public static Rival elegir(int nivelJugador, Random random) {
        List<Rival> bolsa = new ArrayList<>();
        for (Rival r : catalogo()) {
            if (nivelJugador >= r.nivelMinimo) {
                int peso = (r.dificultad == NORMAL) ? 6 : 3;
                for (int i = 0; i < peso; i++) {
                    bolsa.add(r);
                }
            }
        }
        return bolsa.get(random.nextInt(bolsa.size()));
    }

    // Porcentaje de monedas y XP que da al ganarle
    public int getRecompensa() {
        switch (dificultad) {
            case JEFE:
                return 250;
            case DIFICIL:
                return 150;
            default:
                return 100;
        }
    }

    public int getNombreRes() { return nombreRes; }
    public int getColorRes() { return colorRes; }
    public int getVidaBase() { return vidaBase; }
    public int getAtaqueBase() { return ataqueBase; }
    public int getDefensaBase() { return defensaBase; }
    public String getHabilidad() { return habilidad; }
    public int getDificultad() { return dificultad; }
}
