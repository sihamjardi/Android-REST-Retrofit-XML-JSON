package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ma.projet.restclient.R;
import ma.projet.restclient.entities.Compte;

/*
    Adapter RecyclerView :
    - Gère l’affichage des comptes
    - Gère les actions modifier / supprimer
*/

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {

    // Interfaces pour communiquer avec MainActivity
    public interface OnDeleteClickListener { void onDeleteClick(Compte compte); }
    public interface OnUpdateClickListener { void onUpdateClick(Compte compte); }

    private final List<Compte> comptes = new ArrayList<>();
    private final OnDeleteClickListener deleteListener;
    private final OnUpdateClickListener updateListener;

    public CompteAdapter(OnDeleteClickListener deleteListener, OnUpdateClickListener updateListener) {
        this.deleteListener = deleteListener;
        this.updateListener = updateListener;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false);
        return new CompteViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        holder.bind(comptes.get(position));
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    /** Met à jour la liste affichée */
    public void updateData(List<Compte> newData) {
        comptes.clear();
        if (newData != null) comptes.addAll(newData);
        notifyDataSetChanged();
    }

    class CompteViewHolder extends RecyclerView.ViewHolder {

        TextView tvId, tvSolde, tvType, tvDate;
        View btnDelete, btnEdit;

        public CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvSolde = itemView.findViewById(R.id.tvSolde);
            tvType = itemView.findViewById(R.id.tvType);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }

        void bind(Compte c) {
            tvId.setText("ID: " + c.getId());
            tvSolde.setText(String.format(Locale.US, "Solde: %.2f", c.getSolde()));
            tvType.setText("Type: " + (c.getType() == null ? "-" : c.getType()));
            tvDate.setText("Date: " + (c.getDateCreation() == null ? "-" : c.getDateCreation()));

            btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDeleteClick(c);
            });

            btnEdit.setOnClickListener(v -> {
                if (updateListener != null) updateListener.onUpdateClick(c);
            });
        }
    }
}