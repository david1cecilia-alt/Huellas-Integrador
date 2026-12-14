package com.patasamigas.huellas.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.patasamigas.huellas.model.Animal;
import com.patasamigas.huellas.model.Registro;

@Database(entities = {Animal.class, Registro.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instancia;

    public abstract HuellasDao dao();

    public static AppDatabase obtener(Context contexto) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(contexto.getApplicationContext(),
                                    AppDatabase.class, "huellas.db")
                            .build();
                }
            }
        }
        return instancia;
    }
}
