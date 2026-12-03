package com.equipo.michifight;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class FotoUtils {
    private static final String NOMBRE_ARCHIVO = "foto_gato.png";
    private static final int PIXELES = 32;   // resolución del efecto pixel (32x32)
    private static final int TAMANIO = 256;  // tamaño final guardado

    // Convierte la foto en pixel art: recorta en cuadrado, reduce y agranda sin suavizar
    public static Bitmap pixelar(Bitmap original) {
        // 1. Recortar un cuadrado del centro
        int lado = Math.min(original.getWidth(), original.getHeight());
        int x = (original.getWidth() - lado) / 2;
        int y = (original.getHeight() - lado) / 2;
        Bitmap cuadrada = Bitmap.createBitmap(original, x, y, lado, lado);

        // 2. Reducir a 32x32: cada pixel será un "bloque"
        Bitmap pequenia = Bitmap.createScaledBitmap(cuadrada, PIXELES, PIXELES, true);

        // 3. Agrandar SIN filtro para que se vean los cuadritos
        return Bitmap.createScaledBitmap(pequenia, TAMANIO, TAMANIO, false);
    }

    // Guarda la imagen en el almacenamiento interno de la app y devuelve su ruta
    public static String guardar(Context context, Bitmap imagen) {
        File archivo = new File(context.getFilesDir(), NOMBRE_ARCHIVO);
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            imagen.compress(Bitmap.CompressFormat.PNG, 100, salida);
            return archivo.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Muestra la foto en un ImageView. Devuelve false si no hay foto válida.
    public static boolean mostrar(ImageView imageView, String ruta) {
        if (ruta == null) {
            return false;
        }
        Bitmap imagen = BitmapFactory.decodeFile(ruta);
        if (imagen == null) {
            return false;
        }
        BitmapDrawable drawable = new BitmapDrawable(imageView.getResources(), imagen);
        drawable.setFilterBitmap(false); // conservar el efecto pixelado al escalar
        imageView.setImageDrawable(drawable);
        return true;
    }

    public static void borrar(String ruta) {
        if (ruta != null) {
            new File(ruta).delete();
        }
    }
}