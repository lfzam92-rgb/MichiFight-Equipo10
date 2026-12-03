package com.equipo.michifight;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

public class BatallaAdapter extends ArrayAdapter<Batalla> {

    public BatallaAdapter(Context context, List<Batalla> batallas) {
        super(context, R.layout.item_batalla, batallas);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // 1. Reutilizar o inflar el layout de la fila
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_batalla, parent, false);
        }

        // 2. Obtener la batalla actual
        Batalla batalla = getItem(position);

        // 3. Referencias a las vistas
        TextView txtResultado = convertView.findViewById(R.id.txtResultado);
        TextView txtFecha = convertView.findViewById(R.id.txtFecha);
        TextView txtRival = convertView.findViewById(R.id.txtRival);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalle);

        // 4. Cargar datos
        if (batalla != null) {
            txtResultado.setText(batalla.getResultado());
            txtResultado.setTextColor(ContextCompat.getColor(getContext(),
                    colorSegunResultado(batalla.getResultado())));
            txtFecha.setText(batalla.getFecha());
            txtRival.setText(getContext().getString(R.string.vs_formato, batalla.getRival()));
            txtDetalle.setText(getContext().getString(R.string.detalle_batalla_formato,
                    batalla.getTurnos(), batalla.getMonedasGanadas()));
        }

        return convertView;
    }

    private int colorSegunResultado(String resultado) {
        switch (resultado) {
            case Batalla.VICTORIA:
                return R.color.verde;
            case Batalla.DERROTA:
                return R.color.rojo;
            default:
                return R.color.amarillo; // HUIDA
        }
    }
}