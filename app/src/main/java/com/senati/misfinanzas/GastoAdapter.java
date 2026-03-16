package com.senati.misfinanzas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GastoAdapter extends RecyclerView.Adapter<GastoAdapter.GastoViewHolder> {

    private List<Gasto> listaGastos;

    public GastoAdapter(List<Gasto> listaGastos) {
        this.listaGastos = listaGastos;
    }

    @NonNull
    @Override
    public GastoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gasto, parent, false);
        return new GastoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull GastoViewHolder holder, int position) {
        Gasto gasto = listaGastos.get(position);

        holder.txtMonto.setText("S/ " + String.format("%.2f", gasto.getMonto()));
        holder.txtFecha.setText(gasto.getFecha());

        if (gasto.getDescripcion() != null && !gasto.getDescripcion().isEmpty()) {
            holder.txtDescripcion.setText(gasto.getDescripcion());
        } else {
            holder.txtDescripcion.setText("Sin descripción");
        }
    }

    @Override
    public int getItemCount() {
        return listaGastos.size();
    }

    public static class GastoViewHolder extends RecyclerView.ViewHolder {

        TextView txtMonto;
        TextView txtFecha;
        TextView txtDescripcion;

        public GastoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMonto = itemView.findViewById(R.id.txtMontoGasto);
            txtFecha = itemView.findViewById(R.id.txtFechaGasto);
            txtDescripcion = itemView.findViewById(R.id.txtDescripcionGasto);
        }
    }
}