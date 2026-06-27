package com.example.navigationview.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.example.navigationview.models.Character;
import com.example.navigationview.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CharacterAdapter extends RecyclerView.Adapter<CharacterAdapter.ViewHolder> {
    private List<Character> characters;

    public CharacterAdapter(List<Character> characters, OnCharacterClickListener listener) {
        this.characters = characters;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.character_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Character character = characters.get(position);
        holder.nameTextView.setText(character.getName());
        holder.raceTextView.setText(character.getSpecies());
        holder.statusTextView.setText(character.getStatus());

        Glide.with(holder.itemView.getContext())
                .load(character.getImage())
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCharacterClick(character);
            }
        });
    }

    @Override
    public int getItemCount() { return characters.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, raceTextView, statusTextView;
        ImageView imageView;

        public ViewHolder(View view) {
            super(view);
            statusTextView = view.findViewById(R.id.tvStatus);
            nameTextView = view.findViewById(R.id.tvName);
            raceTextView = view.findViewById(R.id.tvRace);
            imageView = view.findViewById(R.id.ivCharacter);
        }
    }

    public void addCharacters(List<Character> newCharacters) {
        int startPosition = this.characters.size();
        this.characters.addAll(newCharacters);
        notifyItemRangeInserted(startPosition, newCharacters.size());
    }

    public interface OnCharacterClickListener {
        void onCharacterClick(Character character);
    }
    private OnCharacterClickListener listener;
}

