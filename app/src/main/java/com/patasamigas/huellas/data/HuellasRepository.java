package com.patasamigas.huellas.data;

import android.app.Activity;
import android.content.Context;

import com.patasamigas.huellas.model.Animal;
import com.patasamigas.huellas.model.Registro;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Encapsula el acceso a Room: toda consulta se lanza en un hilo de fondo
 * y el resultado se entrega en el hilo principal con runOnUiThread.
 */
public class HuellasRepository {

    public interface Callback<T> {
        void onResultado(T resultado);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final HuellasDao dao;
    private final Activity actividad;

    public HuellasRepository(Context contexto, Activity actividad) {
        this.dao = AppDatabase.obtener(contexto).dao();
        this.actividad = actividad;
    }

    public void animales(Callback<List<Animal>> callback) {
        executor.execute(() -> {
            List<Animal> resultado = dao.animales();
            actividad.runOnUiThread(() -> callback.onResultado(resultado));
        });
    }

    public void porEstado(String estado, Callback<List<Animal>> callback) {
        executor.execute(() -> {
            List<Animal> resultado = dao.porEstado(estado);
            actividad.runOnUiThread(() -> callback.onResultado(resultado));
        });
    }

    public void animal(int id, Callback<Animal> callback) {
        executor.execute(() -> {
            Animal resultado = dao.animal(id);
            actividad.runOnUiThread(() -> callback.onResultado(resultado));
        });
    }

    public void guardar(Animal animal, Runnable alTerminar) {
        executor.execute(() -> {
            if (animal.id == 0) {
                dao.insertar(animal);
            } else {
                dao.actualizar(animal);
            }
            actividad.runOnUiThread(alTerminar);
        });
    }

    public void registros(int animalId, Callback<List<Registro>> callback) {
        executor.execute(() -> {
            List<Registro> resultado = dao.registros(animalId);
            actividad.runOnUiThread(() -> callback.onResultado(resultado));
        });
    }

    public void insertar(Registro registro, Runnable alTerminar) {
        executor.execute(() -> {
            dao.insertar(registro);
            actividad.runOnUiThread(alTerminar);
        });
    }

    public void borrar(Registro registro, Runnable alTerminar) {
        executor.execute(() -> {
            dao.borrar(registro);
            actividad.runOnUiThread(alTerminar);
        });
    }
}
