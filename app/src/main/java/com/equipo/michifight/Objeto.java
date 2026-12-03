package com.equipo.michifight;

import android.content.Context;

public class Objeto {
    // Tipos
    public static final String POCION = "POCION";
    public static final String ARMA = "ARMA";
    // Efectos
    public static final String CURAR = "CURAR";
    public static final String FUERZA = "FUERZA";
    public static final String ESCUDO = "ESCUDO";
    public static final String ATAQUE = "ATAQUE";

    private int id;
    private String nombre;
    private String tipo;
    private String efecto;
    private int valor;
    private int cantidad;
    private int precio;
    private boolean equipado;

    public Objeto(int id, String nombre, String tipo, String efecto,
                  int valor, int cantidad, int precio, boolean equipado) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.efecto = efecto;
        this.valor = valor;
        this.cantidad = cantidad;
        this.precio = precio;
        this.equipado = equipado;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public String getEfecto() { return efecto; }
    public int getValor() { return valor; }
    public int getPrecio() { return precio; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public boolean isEquipado() { return equipado; }
    public void setEquipado(boolean equipado) { this.equipado = equipado; }

    public boolean esArma() {
        return ARMA.equals(tipo);
    }

    // Texto que explica qué hace el objeto
    public String getDescripcion(Context context) {
        switch (efecto) {
            case CURAR:
                return context.getString(R.string.desc_curar, valor);
            case FUERZA:
                return context.getString(R.string.desc_fuerza, valor);
            case ESCUDO:
                return context.getString(R.string.desc_escudo, valor);
            default:
                return context.getString(R.string.desc_arma, valor);
        }
    }
}