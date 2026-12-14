package com.patasamigas.huellas.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.patasamigas.huellas.model.Animal;
import com.patasamigas.huellas.model.Registro;

import java.util.List;

@Dao
public interface HuellasDao {

    @Query("SELECT * FROM animales ORDER BY nombre")
    List<Animal> animales();

    @Query("SELECT * FROM animales WHERE estado = :estado ORDER BY nombre")
    List<Animal> porEstado(String estado);

    @Query("SELECT * FROM animales WHERE id = :id")
    Animal animal(int id);

    @Insert
    long insertar(Animal a);

    @Update
    void actualizar(Animal a);

    @Query("SELECT * FROM registros WHERE animalId = :id ORDER BY fechaHora DESC")
    List<Registro> registros(int id);

    @Insert
    void insertar(Registro r);

    @Delete
    void borrar(Registro r);
}
