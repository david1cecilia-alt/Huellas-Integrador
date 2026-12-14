package com.patasamigas.huellas;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.patasamigas.huellas.util.Prefs;

public class HuellasApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        boolean modoOscuro = new Prefs(this).isModoOscuro();
        AppCompatDelegate.setDefaultNightMode(
                modoOscuro ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
