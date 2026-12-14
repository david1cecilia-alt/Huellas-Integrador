package com.patasamigas.huellas.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "animales")
public class Animal {

    public static final String ESPECIE_PERRO = "Perro";
    public static final String ESPECIE_GATO = "Gato";
    public static final String ESPECIE_OTRO = "Otro";

    public static final String ESTADO_EN_ACOGIDA = "EN_ACOGIDA";
    public static final String ESTADO_RESERVADO = "RESERVADO";
    public static final String ESTADO_ADOPTADO = "ADOPTADO";

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String nombre = "";

    public String especie;
    public String estado;
    public long fechaEntrada;
    public String fotoUri;
}
