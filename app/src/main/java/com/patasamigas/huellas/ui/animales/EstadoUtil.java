package com.patasamigas.huellas.ui.animales;

import android.content.Context;
import androidx.core.content.ContextCompat;

import com.patasamigas.huellas.R;
import com.patasamigas.huellas.model.Animal;

public final class EstadoUtil {

    private EstadoUtil() {
    }

    public static String etiqueta(Context contexto, String estado) {
        if (Animal.ESTADO_RESERVADO.equals(estado)) {
            return contexto.getString(R.string.estado_reservado);
        } else if (Animal.ESTADO_ADOPTADO.equals(estado)) {
            return contexto.getString(R.string.estado_adoptado);
        }
        return contexto.getString(R.string.estado_en_acogida);
    }

    public static int color(Context contexto, String estado) {
        if (Animal.ESTADO_RESERVADO.equals(estado)) {
            return ContextCompat.getColor(contexto, R.color.patas_estado_reservado);
        } else if (Animal.ESTADO_ADOPTADO.equals(estado)) {
            return ContextCompat.getColor(contexto, R.color.patas_estado_adoptado);
        }
        return ContextCompat.getColor(contexto, R.color.patas_estado_acogida);
    }
}
