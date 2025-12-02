package com.example.medicamentos;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MedicamentoAdapter extends RecyclerView.Adapter<MedicamentoAdapter.ViewHolder> {

    private List<Medicamento> listaMedicamentos;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;
    private OnStatusClickListener statusClickListener;

    public MedicamentoAdapter(List<Medicamento> listaMedicamentos) {
        this.listaMedicamentos = listaMedicamentos;
    }

    public interface OnItemClickListener {
        void onItemClick(Medicamento medicamento);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Medicamento medicamento);
    }

    public interface OnStatusClickListener {
        void onStatusClick(Medicamento medicamento, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setOnStatusClickListener(OnStatusClickListener listener) {
        this.statusClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicamento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicamento medicamento = listaMedicamentos.get(position);

        holder.txtNome.setText(medicamento.getNome());
        holder.txtDescricao.setText(medicamento.getDescricao());
        holder.txtHorario.setText(medicamento.getHorario());

        if (medicamento.isTomado()) {
            holder.imgStatus.setColorFilter(Color.GREEN);
        } else {
            holder.imgStatus.setColorFilter(Color.RED);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(medicamento);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(medicamento);
                return true;
            }
            return false;
        });

        holder.imgStatus.setOnClickListener(v -> {
            if (statusClickListener != null) {
                statusClickListener.onStatusClick(medicamento, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMedicamentos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome, txtDescricao, txtHorario;
        ImageView imgStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.txtNomeMedicamento);
            txtDescricao = itemView.findViewById(R.id.txtDescricaoMedicamento);
            txtHorario = itemView.findViewById(R.id.txtHorarioMedicamento);
            imgStatus = itemView.findViewById(R.id.imgStatus);
        }
    }
}