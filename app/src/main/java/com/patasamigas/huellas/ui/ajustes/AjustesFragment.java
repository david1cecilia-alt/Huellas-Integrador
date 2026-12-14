package com.patasamigas.huellas.ui.ajustes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.patasamigas.huellas.R;
import com.patasamigas.huellas.util.Prefs;

public class AjustesFragment extends Fragment {

    private Prefs prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ajustes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        prefs = new Prefs(requireContext());

        TextInputEditText campoVoluntario = vista.findViewById(R.id.campo_voluntario);
        SwitchMaterial switchModoOscuro = vista.findViewById(R.id.switch_modo_oscuro);

        campoVoluntario.setText(prefs.getVoluntario(""));
        switchModoOscuro.setChecked(prefs.isModoOscuro());

        vista.findViewById(R.id.boton_guardar_ajustes).setOnClickListener(v -> {
            String nombre = campoVoluntario.getText() == null ? "" : campoVoluntario.getText().toString().trim();
            prefs.setVoluntario(nombre.isEmpty() ? getString(R.string.voluntario_por_defecto) : nombre);

            boolean modoOscuro = switchModoOscuro.isChecked();
            boolean cambioModoOscuro = modoOscuro != prefs.isModoOscuro();
            prefs.setModoOscuro(modoOscuro);

            Toast.makeText(requireContext(), R.string.ajustes_guardados, Toast.LENGTH_SHORT).show();

            if (cambioModoOscuro) {
                AppCompatDelegate.setDefaultNightMode(
                        modoOscuro ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }
}
