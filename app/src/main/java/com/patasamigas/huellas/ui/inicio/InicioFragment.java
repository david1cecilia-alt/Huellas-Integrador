package com.patasamigas.huellas.ui.inicio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.patasamigas.huellas.R;
import com.patasamigas.huellas.util.Prefs;

public class InicioFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        Prefs prefs = new Prefs(requireContext());
        String voluntario = prefs.getVoluntario(getString(R.string.voluntario_por_defecto));

        TextView textoSaludo = vista.findViewById(R.id.texto_saludo);
        textoSaludo.setText(getString(R.string.saludo_formato, voluntario));

        vista.findViewById(R.id.boton_ver_animales).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_inicio_a_animales));

        vista.findViewById(R.id.boton_ajustes).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_inicio_a_ajustes));
    }
}
