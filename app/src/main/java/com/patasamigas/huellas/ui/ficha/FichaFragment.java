package com.patasamigas.huellas.ui.ficha;

import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.patasamigas.huellas.R;
import com.patasamigas.huellas.data.HuellasRepository;
import com.patasamigas.huellas.model.Animal;
import com.patasamigas.huellas.model.Registro;
import com.patasamigas.huellas.ui.animales.EstadoUtil;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class FichaFragment extends Fragment {

    private HuellasRepository repositorio;
    private int animalId;
    private RegistroAdapter adapter;
    private View textoSinRegistros;
    private Registro registroSeleccionado;
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ficha, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        animalId = FichaFragmentArgs.fromBundle(getArguments()).getAnimalId();
        repositorio = new HuellasRepository(requireContext(), requireActivity());
        textoSinRegistros = vista.findViewById(R.id.texto_sin_registros);

        RecyclerView lista = vista.findViewById(R.id.lista_registros);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RegistroAdapter(this::registerForContextMenu);
        lista.setAdapter(adapter);
        registerForContextMenu(lista);

        vista.findViewById(R.id.boton_registrar_paseo).setOnClickListener(v ->
                registrar(Registro.TIPO_PASEO));
        vista.findViewById(R.id.boton_registrar_medicacion).setOnClickListener(v ->
                registrar(Registro.TIPO_MEDICACION));

        requireActivity().addMenuProvider(crearMenuProvider(), getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarAnimal();
        cargarRegistros();
    }

    private MenuProvider crearMenuProvider() {
        return new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_ficha, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.menu_editar_animal) {
                    Navigation.findNavController(requireView())
                            .navigate(FichaFragmentDirections.actionFichaAEdicion(animalId));
                    return true;
                }
                return false;
            }
        };
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                     @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getTag() instanceof Registro) {
            registroSeleccionado = (Registro) v.getTag();
            requireActivity().getMenuInflater().inflate(R.menu.menu_registro_contextual, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_eliminar && registroSeleccionado != null) {
            confirmarEliminacion(registroSeleccionado);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void confirmarEliminacion(Registro registro) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialogo_eliminar_titulo)
                .setMessage(R.string.dialogo_eliminar_mensaje)
                .setPositiveButton(R.string.dialogo_eliminar_confirmar, (dialog, which) -> eliminar(registro))
                .setNegativeButton(R.string.dialogo_eliminar_cancelar, null)
                .show();
    }

    private void eliminar(Registro registro) {
        repositorio.borrar(registro, () -> {
            if (!isAdded()) {
                return;
            }
            cargarRegistros();
            Snackbar.make(requireView(), R.string.snackbar_registro_eliminado, Snackbar.LENGTH_LONG)
                    .setAction(R.string.snackbar_deshacer, v -> repositorio.insertar(registro, this::cargarRegistros))
                    .show();
        });
    }

    private void registrar(String tipo) {
        Registro registro = new Registro();
        registro.animalId = animalId;
        registro.tipo = tipo;
        registro.fechaHora = System.currentTimeMillis();
        registro.voluntario = new com.patasamigas.huellas.util.Prefs(requireContext())
                .getVoluntario(getString(R.string.voluntario_por_defecto));
        repositorio.insertar(registro, this::cargarRegistros);
    }

    private void cargarAnimal() {
        repositorio.animal(animalId, animal -> {
            if (!isAdded() || animal == null) {
                return;
            }
            mostrarAnimal(animal);
        });
    }

    private void mostrarAnimal(Animal animal) {
        TextView textoNombre = requireView().findViewById(R.id.texto_nombre_animal);
        TextView textoEspecie = requireView().findViewById(R.id.texto_especie_animal);
        TextView textoFecha = requireView().findViewById(R.id.texto_fecha_entrada);
        ImageView imagen = requireView().findViewById(R.id.imagen_animal);

        textoNombre.setText(animal.nombre);
        textoEspecie.setText(getString(R.string.especie_estado_formato,
                animal.especie, EstadoUtil.etiqueta(requireContext(), animal.estado)));
        textoFecha.setText(getString(R.string.fecha_entrada_formato,
                getString(R.string.hint_fecha_entrada), formatoFecha.format(animal.fechaEntrada)));

        if (animal.fotoUri != null) {
            imagen.setImageURI(Uri.parse(animal.fotoUri));
        }
    }

    private void cargarRegistros() {
        repositorio.registros(animalId, this::mostrarRegistros);
    }

    private void mostrarRegistros(List<Registro> registros) {
        if (!isAdded()) {
            return;
        }
        adapter.actualizar(registros);
        textoSinRegistros.setVisibility(registros.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
