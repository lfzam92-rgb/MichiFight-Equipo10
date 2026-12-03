package com.equipo.michifight;

public class Batalla {
    public static final String VICTORIA = "VICTORIA";
    public static final String DERROTA = "DERROTA";
    public static final String HUIDA = "HUIDA";

    private int id;
    private String rival;
    private String resultado;
    private int turnos;
    private int monedasGanadas;
    private String fecha;

    public Batalla(int id, String rival, String resultado, int turnos,
                   int monedasGanadas, String fecha) {
        this.id = id;
        this.rival = rival;
        this.resultado = resultado;
        this.turnos = turnos;
        this.monedasGanadas = monedasGanadas;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public String getRival() { return rival; }
    public String getResultado() { return resultado; }
    public int getTurnos() { return turnos; }
    public int getMonedasGanadas() { return monedasGanadas; }
    public String getFecha() { return fecha; }
}