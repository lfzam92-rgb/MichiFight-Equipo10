package com.equipo.michifight;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MichiDBHelper extends SQLiteOpenHelper {
    private static final String DB_NOMBRE = "michifight.db";
    private static final int DB_VERSION = 2; // v2: se agregó la columna precio

    public MichiDBHelper(Context context) {
        super(context, DB_NOMBRE, null, DB_VERSION);
    }

    // Se ejecuta cuando la base de datos NO existe (instalación nueva)
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE gato (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "clase TEXT NOT NULL, " +
                "nivel INTEGER NOT NULL DEFAULT 1, " +
                "experiencia INTEGER NOT NULL DEFAULT 0, " +
                "vida_max INTEGER NOT NULL, " +
                "ataque INTEGER NOT NULL, " +
                "defensa INTEGER NOT NULL, " +
                "monedas INTEGER NOT NULL DEFAULT 0, " +
                "foto TEXT)");

        db.execSQL("CREATE TABLE objeto (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "tipo TEXT NOT NULL, " +       // POCION o ARMA
                "efecto TEXT NOT NULL, " +     // CURAR, FUERZA, ESCUDO, ATAQUE
                "valor INTEGER NOT NULL, " +   // cuánto cura / cuánto aumenta
                "cantidad INTEGER NOT NULL DEFAULT 0, " +
                "equipado INTEGER NOT NULL DEFAULT 0, " + // 1 = arma equipada
                "precio INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE batalla (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "rival TEXT NOT NULL, " +
                "resultado TEXT NOT NULL, " +  // VICTORIA, DERROTA o HUIDA
                "turnos INTEGER NOT NULL, " +
                "monedas_ganadas INTEGER NOT NULL DEFAULT 0, " +
                "fecha TEXT NOT NULL)");

        // Catálogo fijo de objetos del juego
        insertarObjeto(db, "Leche tibia", Objeto.POCION, Objeto.CURAR, 15, 10);
        insertarObjeto(db, "Atún energético", Objeto.POCION, Objeto.FUERZA, 3, 15);
        insertarObjeto(db, "Caja de cartón", Objeto.POCION, Objeto.ESCUDO, 3, 12);
        insertarObjeto(db, "Garras afiladas", Objeto.ARMA, Objeto.ATAQUE, 2, 30);
        insertarObjeto(db, "Cascabel trueno", Objeto.ARMA, Objeto.ATAQUE, 4, 60);
    }

    // Se ejecuta cuando la base de datos ya existía con una versión anterior.
    // Se modifica la tabla sin borrar los datos del jugador.
    @Override
    public void onUpgrade(SQLiteDatabase db, int versionAnterior, int versionNueva) {
        if (versionAnterior < 2) {
            db.execSQL("ALTER TABLE objeto ADD COLUMN precio INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE objeto SET precio = 10 WHERE nombre = 'Leche tibia'");
            db.execSQL("UPDATE objeto SET precio = 15 WHERE nombre = 'Atún energético'");
            db.execSQL("UPDATE objeto SET precio = 12 WHERE nombre = 'Caja de cartón'");
            db.execSQL("UPDATE objeto SET precio = 30 WHERE nombre = 'Garras afiladas'");
            db.execSQL("UPDATE objeto SET precio = 60 WHERE nombre = 'Cascabel trueno'");
        }
    }

    private void insertarObjeto(SQLiteDatabase db, String nombre, String tipo,
                                String efecto, int valor, int precio) {
        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("tipo", tipo);
        valores.put("efecto", efecto);
        valores.put("valor", valor);
        valores.put("cantidad", 0);
        valores.put("precio", precio);
        db.insert("objeto", null, valores);
    }

    // ==================== GATO ====================

    // Guarda un gato nuevo y le da su kit inicial (2 leches tibias)
    public void guardarGato(Gato gato) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("gato", null, null); // solo existe un michi por partida

        ContentValues valores = new ContentValues();
        valores.put("nombre", gato.getNombre());
        valores.put("clase", gato.getClase());
        valores.put("nivel", gato.getNivel());
        valores.put("experiencia", gato.getExperiencia());
        valores.put("vida_max", gato.getVidaMax());
        valores.put("ataque", gato.getAtaque());
        valores.put("defensa", gato.getDefensa());
        valores.put("monedas", gato.getMonedas());
        valores.put("foto", gato.getFoto());
        long id = db.insert("gato", null, valores);
        gato.setId((int) id);

        // Reiniciar inventario y dar objetos iniciales
        ContentValues reinicio = new ContentValues();
        reinicio.put("cantidad", 0);
        reinicio.put("equipado", 0);
        db.update("objeto", reinicio, null, null);
        db.execSQL("UPDATE objeto SET cantidad = 2 WHERE nombre = 'Leche tibia'");
    }

    // Devuelve el gato guardado, o null si todavía no se ha creado
    public Gato obtenerGato() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM gato LIMIT 1", null);
        Gato gato = null;
        if (cursor.moveToFirst()) {
            gato = new Gato(
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("clase")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("vida_max")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("ataque")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("defensa"))
            );
            gato.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            gato.setNivel(cursor.getInt(cursor.getColumnIndexOrThrow("nivel")));
            gato.setExperiencia(cursor.getInt(cursor.getColumnIndexOrThrow("experiencia")));
            gato.setMonedas(cursor.getInt(cursor.getColumnIndexOrThrow("monedas")));
            gato.setFoto(cursor.getString(cursor.getColumnIndexOrThrow("foto")));
        }
        cursor.close();
        return gato;
    }

    // Actualiza nivel, stats, monedas y foto
    public void actualizarGato(Gato gato) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nivel", gato.getNivel());
        valores.put("experiencia", gato.getExperiencia());
        valores.put("vida_max", gato.getVidaMax());
        valores.put("ataque", gato.getAtaque());
        valores.put("defensa", gato.getDefensa());
        valores.put("monedas", gato.getMonedas());
        valores.put("foto", gato.getFoto());
        db.update("gato", valores, "id = ?", new String[]{String.valueOf(gato.getId())});
    }

    // ==================== OBJETOS ====================

    // Convierte la fila actual del cursor en un Objeto
    private Objeto leerObjeto(Cursor cursor) {
        return new Objeto(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                cursor.getString(cursor.getColumnIndexOrThrow("efecto")),
                cursor.getInt(cursor.getColumnIndexOrThrow("valor")),
                cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")),
                cursor.getInt(cursor.getColumnIndexOrThrow("precio")),
                cursor.getInt(cursor.getColumnIndexOrThrow("equipado")) == 1
        );
    }

    // Todo el catálogo: primero pociones, luego armas
    public List<Objeto> obtenerObjetos() {
        List<Objeto> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM objeto ORDER BY tipo DESC, precio ASC", null);
        while (cursor.moveToNext()) {
            lista.add(leerObjeto(cursor));
        }
        cursor.close();
        return lista;
    }

    // Solo las pociones que el jugador tiene (para usarlas en batalla)
    public List<Objeto> obtenerPocionesDisponibles() {
        List<Objeto> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM objeto WHERE tipo = ? AND cantidad > 0 ORDER BY precio ASC",
                new String[]{Objeto.POCION});
        while (cursor.moveToNext()) {
            lista.add(leerObjeto(cursor));
        }
        cursor.close();
        return lista;
    }

    // El arma equipada, o null si no hay ninguna
    public Objeto obtenerArmaEquipada() {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM objeto WHERE tipo = ? AND equipado = 1 LIMIT 1",
                new String[]{Objeto.ARMA});
        Objeto arma = null;
        if (cursor.moveToFirst()) {
            arma = leerObjeto(cursor);
        }
        cursor.close();
        return arma;
    }

    // Compra un objeto si alcanzan las monedas. Las armas solo se compran una vez.
    public boolean comprarObjeto(Objeto objeto, Gato gato) {
        if (gato.getMonedas() < objeto.getPrecio()) {
            return false;
        }
        if (objeto.esArma() && objeto.getCantidad() > 0) {
            return false;
        }
        gato.setMonedas(gato.getMonedas() - objeto.getPrecio());
        actualizarGato(gato);
        getWritableDatabase().execSQL(
                "UPDATE objeto SET cantidad = cantidad + 1 WHERE id = ?",
                new Object[]{objeto.getId()});
        objeto.setCantidad(objeto.getCantidad() + 1);
        return true;
    }

    // Gasta una unidad de una poción
    public void usarObjeto(int idObjeto) {
        getWritableDatabase().execSQL(
                "UPDATE objeto SET cantidad = cantidad - 1 WHERE id = ? AND cantidad > 0",
                new Object[]{idObjeto});
    }

    // Equipa un arma (y desequipa las demás) o la guarda
    public void equiparArma(int idArma, boolean equipar) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE objeto SET equipado = 0 WHERE tipo = ?", new Object[]{Objeto.ARMA});
        if (equipar) {
            db.execSQL("UPDATE objeto SET equipado = 1 WHERE id = ?", new Object[]{idArma});
        }
    }

    // ==================== BATALLAS ====================

    // Registra el resultado de una pelea en el historial
    public void guardarBatalla(String rival, String resultado, int turnos, int monedasGanadas) {
        SQLiteDatabase db = getWritableDatabase();
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        ContentValues valores = new ContentValues();
        valores.put("rival", rival);
        valores.put("resultado", resultado);
        valores.put("turnos", turnos);
        valores.put("monedas_ganadas", monedasGanadas);
        valores.put("fecha", fecha);
        db.insert("batalla", null, valores);
    }

    // Todas las batallas, la más reciente primero
    public List<Batalla> obtenerBatallas() {
        List<Batalla> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM batalla ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            lista.add(new Batalla(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("rival")),
                    cursor.getString(cursor.getColumnIndexOrThrow("resultado")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("turnos")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("monedas_ganadas")),
                    cursor.getString(cursor.getColumnIndexOrThrow("fecha"))
            ));
        }
        cursor.close();
        return lista;
    }

    // Cuántas batallas tienen cierto resultado (VICTORIA, DERROTA o HUIDA)
    public int contarResultado(String resultado) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM batalla WHERE resultado = ?",
                new String[]{resultado});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // Suma de todas las monedas ganadas en batallas
    public int totalMonedasGanadas() {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT IFNULL(SUM(monedas_ganadas), 0) FROM batalla", null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // Elimina todo el historial
    public void borrarHistorial() {
        getWritableDatabase().delete("batalla", null, null);
    }
}