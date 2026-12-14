package com.patasamigas.huellas.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "registros",
        foreignKeys = @ForeignKey(entity = Animal.class, parentColumns = "id",
                childColumns = "animalId", onDelete = ForeignKey.CASCADE),
        indices = @Index("animalId"))
public class Registro {

    public static final String TIPO_PASEO = "PASEO";
    public static final String TIPO_MEDICACION = "MEDICACION";

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int animalId;
    public String tipo;
    public long fechaHora;
    public String voluntario;
}
