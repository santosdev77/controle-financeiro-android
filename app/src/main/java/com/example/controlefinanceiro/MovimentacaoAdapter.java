package com.example.controlefinanceiro;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controlefinanceiro.model.Movimentacao;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter responsável por vincular a lista de {@link Movimentacao} ao RecyclerView da tela principal (RF02).
 */
public class MovimentacaoAdapter extends RecyclerView.Adapter<MovimentacaoAdapter.ViewHolder> {

    public interface OnItemActionListener {
        void onEditarClick(Movimentacao movimentacao);
        void onExcluirClick(Movimentacao movimentacao);
    }

    private List<Movimentacao> movimentacoes;
    private final OnItemActionListener listener;
    private final NumberFormat formatoMoeda;

    public MovimentacaoAdapter(List<Movimentacao> movimentacoes, OnItemActionListener listener) {
        this.movimentacoes = movimentacoes;
        this.listener = listener;
        this.formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    }

    public void atualizarLista(List<Movimentacao> novaLista) {
        this.movimentacoes = novaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movimentacao, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movimentacao item = movimentacoes.get(position);

        holder.tvDescricao.setText(item.getDescricao());
        holder.tvDetalhes.setText(item.getCategoria() + " • " + item.getData());

        boolean isReceita = Movimentacao.TIPO_RECEITA.equals(item.getTipo());
        String prefixo = isReceita ? "+ " : "- ";
        holder.tvValor.setText(prefixo + formatoMoeda.format(item.getValor()));
        holder.tvValor.setTextColor(Color.parseColor(isReceita ? "#16A34A" : "#DC2626"));

        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(item));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluirClick(item));
    }

    @Override
    public int getItemCount() {
        return movimentacoes != null ? movimentacoes.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescricao;
        TextView tvDetalhes;
        TextView tvValor;
        Button btnEditar;
        Button btnExcluir;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescricao = itemView.findViewById(R.id.tvItemDescricao);
            tvDetalhes = itemView.findViewById(R.id.tvItemDetalhes);
            tvValor = itemView.findViewById(R.id.tvItemValor);
            btnEditar = itemView.findViewById(R.id.btnEditarItem);
            btnExcluir = itemView.findViewById(R.id.btnExcluirItem);
        }
    }
}