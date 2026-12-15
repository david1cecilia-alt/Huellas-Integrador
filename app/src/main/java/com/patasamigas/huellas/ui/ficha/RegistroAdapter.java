package com.patasamigas.huellas.ui.ficha;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.patasamigas.huellas.R;
import com.patasamigas.huellas.model.Registro;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RegistroAdapter extends RecyclerView.Adapter<RegistroAdapter.RegistroViewHolder> {

    public interface RegistrarContextMenu {
        void registrar(View vista);
    }

    private final List<Registro> registros = new ArrayList<>();
    private final RegistrarContextMenu registrador;
    private final SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public RegistroAdapter(RegistrarContextMenu registrador) {
        this.registrador = registrador;
    }

    public void actualizar(List<Registro> nuevosRegistros) {
        registros.clear();
        registros.addAll(nuevosRegistros);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RegistroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_registro, parent, false);
        return new RegistroViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull RegistroViewHolder holder, int position) {
        Registro registro = registros.get(position);
        String tipo = Registro.TIPO_PASEO.equals(registro.tipo)
                ? holder.itemView.getContext().getString(R.string.registro_paseo)
                : holder.itemView.getContext().getString(R.string.registro_medicacion);
        holder.textoTipo.setText(holder.itemView.getContext().getString(
                R.string.registro_tipo_fecha_formato, tipo, formato.format(registro.fechaHora)));
        holder.textoVoluntario.setText(
                holder.itemView.getContext().getString(R.string.registro_voluntario_formato, registro.voluntario));
        holder.itemView.setTag(registro);
        registrador.registrar(holder.itemView);
    }

    @Override
    public int getItemCount() {
        return registros.size();
    }

    static class RegistroViewHolder extends RecyclerView.ViewHolder {
        final TextView textoTipo;
        final TextView textoVoluntario;

        RegistroViewHolder(@NonNull View itemView) {
            super(itemView);
            textoTipo = itemView.findViewById(R.id.texto_tipo);
            textoVoluntario = itemView.findViewById(R.id.texto_voluntario);
        }
    }
}
