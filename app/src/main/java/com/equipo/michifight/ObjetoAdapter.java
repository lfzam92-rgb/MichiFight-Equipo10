package com.equipo.michifight;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

public class ObjetoAdapter extends ArrayAdapter<Objeto> {

    // La Activity implementa esto para saber qué botón se presionó
    public interface OnAccionListener {
        void onAccion(Objeto objeto);
    }

    private final OnAccionListener listener;

    public ObjetoAdapter(Context context, List<Objeto> objetos, OnAccionListener listener) {
        super(context, R.layout.item_objeto, objetos);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // 1. Reutilizar o inflar el layout de la fila
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_objeto, parent, false);
        }

        // 2. Obtener el objeto actual
        final Objeto objeto = getItem(position);

        // 3. Referencias a las vistas
        TextView txtNombre = convertView.findViewById(R.id.txtNombreObjeto);
        TextView txtCantidad = convertView.findViewById(R.id.txtCantidad);
        TextView txtDescripcion = convertView.findViewById(R.id.txtDescripcion);
        Button btnAccion = convertView.findViewById(R.id.btnAccion);

        // 4. Cargar datos
        if (objeto != null) {
            txtNombre.setText(objeto.getNombre());
            txtNombre.setTextColor(ContextCompat.getColor(getContext(),
                    colorSegunEfecto(objeto.getEfecto())));
            txtDescripcion.setText(objeto.getDescripcion(getContext()));

            if (objeto.esArma() && objeto.getCantidad() > 0) {
                // Arma comprada: se puede equipar o guardar
                txtCantidad.setText(R.string.arma_tuya);
                btnAccion.setText(objeto.isEquipado() ? R.string.btn_equipada : R.string.btn_equipar);
            } else {
                // Poción, o arma aún no comprada: botón de compra
                txtCantidad.setText(objeto.esArma() ? ""
                        : getContext().getString(R.string.cantidad_formato, objeto.getCantidad()));
                btnAccion.setText(getContext().getString(R.string.btn_comprar_formato,
                        objeto.getPrecio()));
            }

            btnAccion.setFocusable(false);
            btnAccion.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onAccion(objeto);
                }
            });
        }

        return convertView;
    }

    private int colorSegunEfecto(String efecto) {
        switch (efecto) {
            case Objeto.CURAR:
                return R.color.verde;
            case Objeto.FUERZA:
                return R.color.rojo;
            case Objeto.ESCUDO:
                return R.color.azul;
            default:
                return R.color.morado; // armas
        }
    }
}