package com.patasamigas.huellas.ui.edicion;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.patasamigas.huellas.R;
import com.patasamigas.huellas.data.HuellasRepository;
import com.patasamigas.huellas.model.Animal;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EdicionFragment extends Fragment {

    private static final String CLAVE_FOTO_PENDIENTE = "foto_pendiente";

    private HuellasRepository repositorio;
    private int animalId;
    private Animal animalExistente;
    private String fotoUriPendiente;
    private Uri fotoUriTemporal;

    private TextInputLayout campoNombreLayout;
    private TextInputEditText campoNombre;
    private Spinner spinnerEspecie;
    private Spinner spinnerEstado;
    private TextView textoFechaElegida;
    private ImageView imagenPreview;

    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private final ActivityResultLauncher<String> solicitarPermisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    lanzarCamara();
                } else {
                    android.widget.Toast.makeText(requireContext(),
                            R.string.permiso_camara_denegado, android.widget.Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> lanzadorCamara =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
                if (exito && fotoUriTemporal != null) {
                    fotoUriPendiente = fotoUriTemporal.toString();
                    imagenPreview.setImageURI(fotoUriTemporal);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edicion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        animalId = EdicionFragmentArgs.fromBundle(getArguments()).getAnimalId();
        repositorio = new HuellasRepository(requireContext(), requireActivity());
        vista.post(() -> {
            androidx.appcompat.widget.Toolbar toolbar = requireActivity().findViewById(R.id.toolbar);
            if (toolbar != null) {
                toolbar.setTitle(animalId == -1 ? R.string.title_alta_animal : R.string.title_editar_animal);
            }
        });

        campoNombreLayout = vista.findViewById(R.id.campo_nombre_layout);
        campoNombre = vista.findViewById(R.id.campo_nombre);
        spinnerEspecie = vista.findViewById(R.id.spinner_especie);
        spinnerEstado = vista.findViewById(R.id.spinner_estado);
        textoFechaElegida = vista.findViewById(R.id.texto_fecha_elegida);
        imagenPreview = vista.findViewById(R.id.imagen_preview);

        configurarSpinners();

        vista.findViewById(R.id.boton_elegir_fecha).setOnClickListener(v -> mostrarSelectorFecha());
        vista.findViewById(R.id.boton_tomar_foto).setOnClickListener(v -> pedirPermisoYTomarFoto());
        vista.findViewById(R.id.boton_guardar).setOnClickListener(v -> guardar());

        if (savedInstanceState != null) {
            fotoUriPendiente = savedInstanceState.getString(CLAVE_FOTO_PENDIENTE);
            if (fotoUriPendiente != null) {
                imagenPreview.setImageURI(Uri.parse(fotoUriPendiente));
            }
        }

        if (animalId != -1) {
            boolean haySavedInstanceState = savedInstanceState != null;
            repositorio.animal(animalId, animal -> {
                if (!isAdded() || animal == null) {
                    return;
                }
                if (haySavedInstanceState) {
                    animalExistente = animal;
                } else {
                    rellenarFormulario(animal);
                }
            });
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (fotoUriPendiente != null) {
            outState.putString(CLAVE_FOTO_PENDIENTE, fotoUriPendiente);
        }
    }

    private void configurarSpinners() {
        List<String> especies = new ArrayList<>();
        especies.add(Animal.ESPECIE_PERRO);
        especies.add(Animal.ESPECIE_GATO);
        especies.add(Animal.ESPECIE_OTRO);
        ArrayAdapter<String> adapterEspecie = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, especies);
        adapterEspecie.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEspecie.setAdapter(adapterEspecie);

        List<String> estados = new ArrayList<>();
        estados.add(Animal.ESTADO_EN_ACOGIDA);
        estados.add(Animal.ESTADO_RESERVADO);
        estados.add(Animal.ESTADO_ADOPTADO);
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, traducirEstados(estados));
        adapterEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(adapterEstado);
    }

    private List<String> traducirEstados(List<String> codigos) {
        List<String> etiquetas = new ArrayList<>();
        for (String codigo : codigos) {
            etiquetas.add(com.patasamigas.huellas.ui.animales.EstadoUtil.etiqueta(requireContext(), codigo));
        }
        return etiquetas;
    }

    private void rellenarFormulario(Animal animal) {
        if (!isAdded() || animal == null) {
            return;
        }
        animalExistente = animal;
        campoNombre.setText(animal.nombre);
        spinnerEspecie.setSelection(indiceDe(animal.especie, Animal.ESPECIE_PERRO, Animal.ESPECIE_GATO, Animal.ESPECIE_OTRO));
        spinnerEstado.setSelection(indiceDe(animal.estado, Animal.ESTADO_EN_ACOGIDA, Animal.ESTADO_RESERVADO, Animal.ESTADO_ADOPTADO));
        if (animal.fechaEntrada > 0) {
            textoFechaElegida.setText(formatoFecha.format(animal.fechaEntrada));
        }
        if (animal.fotoUri != null) {
            fotoUriPendiente = animal.fotoUri;
            imagenPreview.setImageURI(Uri.parse(animal.fotoUri));
        }
    }

    private int indiceDe(String valor, String... posibles) {
        for (int i = 0; i < posibles.length; i++) {
            if (posibles[i].equals(valor)) {
                return i;
            }
        }
        return 0;
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();
        try {
            if (!getString(R.string.fecha_sin_elegir).equals(textoFechaElegida.getText().toString())) {
                calendario.setTime(formatoFecha.parse(textoFechaElegida.getText().toString()));
            }
        } catch (ParseException ignorada) {
            // Si el texto no es una fecha válida se usa la fecha actual como punto de partida.
        }

        DatePickerDialog dialogo = new DatePickerDialog(requireContext(),
                (DatePicker vista, int anio, int mes, int dia) -> {
                    Calendar elegido = Calendar.getInstance();
                    elegido.set(anio, mes, dia, 0, 0, 0);
                    textoFechaElegida.setText(formatoFecha.format(elegido.getTime()));
                },
                calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));
        dialogo.show();
    }

    private void pedirPermisoYTomarFoto() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            lanzarCamara();
        } else {
            solicitarPermisoCamara.launch(Manifest.permission.CAMERA);
        }
    }

    private void lanzarCamara() {
        try {
            File directorio = new File(requireContext().getExternalFilesDir(null), "fotos");
            if (!directorio.exists()) {
                directorio.mkdirs();
            }
            File archivo = File.createTempFile("animal_", ".jpg", directorio);
            fotoUriTemporal = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", archivo);
            lanzadorCamara.launch(fotoUriTemporal);
        } catch (IOException excepcion) {
            android.widget.Toast.makeText(requireContext(), excepcion.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void guardar() {
        String nombre = campoNombre.getText() == null ? "" : campoNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            campoNombreLayout.setError(getString(R.string.error_nombre_obligatorio));
            return;
        }
        campoNombreLayout.setError(null);

        Animal animal = animalExistente != null ? animalExistente : new Animal();
        animal.nombre = nombre;
        animal.especie = (String) spinnerEspecie.getSelectedItem();
        animal.estado = codigoEstadoSeleccionado();
        animal.fotoUri = fotoUriPendiente;
        if (!getString(R.string.fecha_sin_elegir).equals(textoFechaElegida.getText().toString())) {
            try {
                animal.fechaEntrada = formatoFecha.parse(textoFechaElegida.getText().toString()).getTime();
            } catch (ParseException ignorada) {
                animal.fechaEntrada = System.currentTimeMillis();
            }
        } else {
            animal.fechaEntrada = System.currentTimeMillis();
        }

        repositorio.guardar(animal, () -> {
            if (isAdded()) {
                Navigation.findNavController(requireView()).popBackStack();
            }
        });
    }

    private String codigoEstadoSeleccionado() {
        String[] codigos = {Animal.ESTADO_EN_ACOGIDA, Animal.ESTADO_RESERVADO, Animal.ESTADO_ADOPTADO};
        return codigos[spinnerEstado.getSelectedItemPosition()];
    }
}
