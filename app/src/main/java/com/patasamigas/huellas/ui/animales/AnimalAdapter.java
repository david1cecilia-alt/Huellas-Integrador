package com.patasamigas.huellas.ui.animales;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.patasamigas.huellas.R;
import com.patasamigas.huellas.model.Animal;

import java.util.ArrayList;
import java.util.List;

public class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.AnimalViewHolder> {

    public interface OnAnimalClickListener {
        void onAnimalClick(Animal animal);
    }

    private final List<Animal> animales = new ArrayList<>();
    private final OnAnimalClickListener listener;

    public AnimalAdapter(OnAnimalClickListener listener) {
        this.listener = listener;
    }

    public void actualizar(List<Animal> nuevosAnimales) {
        animales.clear();
        animales.addAll(nuevosAnimales);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_animal, parent, false);
        return new AnimalViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull AnimalViewHolder holder, int position) {
        holder.enlazar(animales.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return animales.size();
    }

    static class AnimalViewHolder extends RecyclerView.ViewHolder {
        private final TextView textoNombre;
        private final TextView textoEspecie;
        private final Chip chipEstado;

        AnimalViewHolder(@NonNull View itemView) {
            super(itemView);
            textoNombre = itemView.findViewById(R.id.texto_nombre);
            textoEspecie = itemView.findViewById(R.id.texto_especie);
            chipEstado = itemView.findViewById(R.id.chip_estado);
        }

        void enlazar(Animal animal, OnAnimalClickListener listener) {
            textoNombre.setText(animal.nombre);
            textoEspecie.setText(animal.especie);
            chipEstado.setText(EstadoUtil.etiqueta(itemView.getContext(), animal.estado));
            chipEstado.setChipBackgroundColor(
                    android.content.res.ColorStateList.valueOf(EstadoUtil.color(itemView.getContext(), animal.estado)));
            itemView.setOnClickListener(v -> listener.onAnimalClick(animal));
        }
    }
}
