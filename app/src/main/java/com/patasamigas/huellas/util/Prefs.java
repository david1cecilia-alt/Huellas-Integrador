package com.patasamigas.huellas.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String ARCHIVO = "huellas_prefs";
    private static final String CLAVE_VOLUNTARIO = "voluntario";
    private static final String CLAVE_MODO_OSCURO = "modo_oscuro";

    private final SharedPreferences prefs;

    public Prefs(Context contexto) {
        prefs = contexto.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public String getVoluntario(String porDefecto) {
        return prefs.getString(CLAVE_VOLUNTARIO, porDefecto);
    }

    public void setVoluntario(String nombre) {
        prefs.edit().putString(CLAVE_VOLUNTARIO, nombre).apply();
    }

    public boolean isModoOscuro() {
        return prefs.getBoolean(CLAVE_MODO_OSCURO, false);
    }

    public void setModoOscuro(boolean activo) {
        prefs.edit().putBoolean(CLAVE_MODO_OSCURO, activo).apply();
    }
}
