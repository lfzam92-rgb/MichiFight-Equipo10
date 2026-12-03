package com.equipo.michifight;

public class Gato {
    // Clases disponibles (se guardan así en la base de datos)
    public static final String CALLEJERO = "CALLEJERO";
    public static final String GORDO = "GORDO";
    public static final String SIAMES = "SIAMES";

    private int id;
    private String nombre;
    private String clase;
    private int nivel;
    private int experiencia;
    private int vidaMax;
    private int ataque;
    private int defensa;
    private int monedas;
    private String foto; // ruta de la foto (la usaremos con la cámara)

    public Gato(String nombre, String clase, int vidaMax, int ataque, int defensa) {
        this.nombre = nombre;
        this.clase = clase;
        this.vidaMax = vidaMax;
        this.ataque = ataque;
        this.defensa = defensa;
        this.nivel = 1;
        this.experiencia = 0;
        this.monedas = 0;
        this.foto = null;
    }

    // Crea un gato con las estadísticas iniciales de su clase
    public static Gato crearSegunClase(String nombre, String clase) {
        switch (clase) {
            case GORDO:
                return new Gato(nombre, GORDO, 40, 4, 4);   // mucha vida, pega poco
            case SIAMES:
                return new Gato(nombre, SIAMES, 24, 8, 2);  // pega fuerte, poca vida
            default:
                return new Gato(nombre, CALLEJERO, 30, 6, 3); // equilibrado
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public String getClase() { return clase; }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }

    public int getExperiencia() { return experiencia; }
    public void setExperiencia(int experiencia) { this.experiencia = experiencia; }

    public int getVidaMax() { return vidaMax; }
    public void setVidaMax(int vidaMax) { this.vidaMax = vidaMax; }

    public int getAtaque() { return ataque; }
    public void setAtaque(int ataque) { this.ataque = ataque; }

    public int getDefensa() { return defensa; }
    public void setDefensa(int defensa) { this.defensa = defensa; }

    public int getMonedas() { return monedas; }
    public void setMonedas(int monedas) { this.monedas = monedas; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}