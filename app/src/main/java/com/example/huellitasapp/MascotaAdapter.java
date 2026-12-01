
package com.example.huellitasapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    private List<Mascota> listaMascotas;
    private OnMascotaClickListener listener;

    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    public MascotaAdapter(List<Mascota> listaMascotas,
                          OnMascotaClickListener listener) {
        this.listaMascotas = listaMascotas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);

        return new MascotaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {
        Mascota mascota = listaMascotas.get(position);

        holder.txtNombre.setText(mascota.getNombre());
        holder.txtEspecie.setText("Especie: " + mascota.getEspecie());
        holder.txtEdad.setText("Edad: " + mascota.getEdad() + " años");
        holder.txtEstado.setText("Estado: " + mascota.getEstado());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMascotaClick(mascota);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMascotas.size();
    }

    public static class MascotaViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre, txtEspecie, txtEdad, txtEstado;

        public MascotaViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombre = itemView.findViewById(R.id.txtNombre);
            txtEspecie = itemView.findViewById(R.id.txtEspecie);
            txtEdad = itemView.findViewById(R.id.txtEdad);
            txtEstado = itemView.findViewById(R.id.txtEstado);
        }
    }
}
