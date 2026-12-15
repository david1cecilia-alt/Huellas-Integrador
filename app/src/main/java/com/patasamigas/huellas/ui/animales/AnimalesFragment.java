package com.patasamigas.huellas.ui.animales;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.patasamigas.huellas.R;
import com.patasamigas.huellas.data.HuellasRepository;
import com.patasamigas.huellas.model.Animal;

import java.util.List;

public class AnimalesFragment extends Fragment {

    private static final String CLAVE_FILTRO_ACTUAL = "filtro_actual";

    private HuellasRepository repositorio;
    private AnimalAdapter adapter;
    private View textoVacio;
    private String filtroActual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_animales, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        if (savedInstanceState != null) {
            filtroActual = savedInstanceState.getString(CLAVE_FILTRO_ACTUAL);
        }

        repositorio = new HuellasRepository(requireContext(), requireActivity());
        textoVacio = vista.findViewById(R.id.texto_vacio);

        RecyclerView lista = vista.findViewById(R.id.lista_animales);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AnimalAdapter(animal -> Navigation.findNavController(vista)
                .navigate(AnimalesFragmentDirections.actionAnimalesAFicha(animal.id)));
        lista.setAdapter(adapter);

        vista.findViewById(R.id.fab_anadir).setOnClickListener(v -> Navigation.findNavController(v)
                .navigate(AnimalesFragmentDirections.actionAnimalesAEdicion(-1)));

        requireActivity().addMenuProvider(crearMenuProvider(), getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarAnimales(filtroActual);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (filtroActual != null) {
            outState.putString(CLAVE_FILTRO_ACTUAL, filtroActual);
        }
    }

    private MenuProvider crearMenuProvider() {
        return new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_animales, menu);
                marcarFiltroActual(menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.filtro_todos) {
                    menuItem.setChecked(true);
                    cargarAnimales(null);
                    return true;
                } else if (id == R.id.filtro_en_acogida) {
                    menuItem.setChecked(true);
                    cargarAnimales(Animal.ESTADO_EN_ACOGIDA);
                    return true;
                } else if (id == R.id.filtro_reservado) {
                    menuItem.setChecked(true);
                    cargarAnimales(Animal.ESTADO_RESERVADO);
                    return true;
                } else if (id == R.id.filtro_adoptado) {
                    menuItem.setChecked(true);
                    cargarAnimales(Animal.ESTADO_ADOPTADO);
                    return true;
                }
                return false;
            }
        };
    }

    private void marcarFiltroActual(Menu menu) {
        int idFiltroActual;
        if (Animal.ESTADO_EN_ACOGIDA.equals(filtroActual)) {
            idFiltroActual = R.id.filtro_en_acogida;
        } else if (Animal.ESTADO_RESERVADO.equals(filtroActual)) {
            idFiltroActual = R.id.filtro_reservado;
        } else if (Animal.ESTADO_ADOPTADO.equals(filtroActual)) {
            idFiltroActual = R.id.filtro_adoptado;
        } else {
            idFiltroActual = R.id.filtro_todos;
        }
        MenuItem item = menu.findItem(idFiltroActual);
        if (item != null) {
            item.setChecked(true);
        }
    }

    private void cargarAnimales(String estado) {
        filtroActual = estado;
        if (estado == null) {
            repositorio.animales(this::mostrarAnimales);
        } else {
            repositorio.porEstado(estado, this::mostrarAnimales);
        }
    }

    private void mostrarAnimales(List<Animal> animales) {
        if (!isAdded()) {
            return;
        }
        adapter.actualizar(animales);
        textoVacio.setVisibility(animales.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
