package com.patasamigas.huellas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.patasamigas.huellas.data.AppDatabase;
import com.patasamigas.huellas.data.HuellasDao;
import com.patasamigas.huellas.model.Animal;
import com.patasamigas.huellas.model.Registro;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class HuellasDaoTest {

    private AppDatabase db;
    private HuellasDao dao;

    @Before
    public void crearBaseDeDatos() {
        Context contexto = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(contexto, AppDatabase.class).build();
        dao = db.dao();
    }

    @After
    public void cerrarBaseDeDatos() {
        db.close();
    }

    @Test
    public void insertarYLeerAnimal() {
        Animal lola = new Animal();
        lola.nombre = "Lola";
        lola.especie = Animal.ESPECIE_PERRO;
        lola.estado = Animal.ESTADO_EN_ACOGIDA;
        lola.fechaEntrada = System.currentTimeMillis();

        long id = dao.insertar(lola);
        Animal leido = dao.animal((int) id);

        assertEquals("Lola", leido.nombre);
        assertEquals(Animal.ESTADO_EN_ACOGIDA, leido.estado);
    }

    @Test
    public void filtrarPorEstado() {
        dao.insertar(crearAnimal("Lola", Animal.ESTADO_EN_ACOGIDA));
        dao.insertar(crearAnimal("Toby", Animal.ESTADO_RESERVADO));
        dao.insertar(crearAnimal("Misi", Animal.ESTADO_EN_ACOGIDA));

        List<Animal> enAcogida = dao.porEstado(Animal.ESTADO_EN_ACOGIDA);

        assertEquals(2, enAcogida.size());
    }

    @Test
    public void borrarAnimalBorraSusRegistrosEnCascada() {
        long id = dao.insertar(crearAnimal("Lola", Animal.ESTADO_EN_ACOGIDA));
        Animal lola = dao.animal((int) id);

        Registro paseo = new Registro();
        paseo.animalId = lola.id;
        paseo.tipo = Registro.TIPO_PASEO;
        paseo.fechaHora = System.currentTimeMillis();
        paseo.voluntario = "Marta";
        dao.insertar(paseo);

        assertEquals(1, dao.registros(lola.id).size());

        db.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM animales WHERE id = " + lola.id);

        assertTrue(dao.registros(lola.id).isEmpty());
    }

    private Animal crearAnimal(String nombre, String estado) {
        Animal animal = new Animal();
        animal.nombre = nombre;
        animal.especie = Animal.ESPECIE_PERRO;
        animal.estado = estado;
        animal.fechaEntrada = System.currentTimeMillis();
        return animal;
    }
}
