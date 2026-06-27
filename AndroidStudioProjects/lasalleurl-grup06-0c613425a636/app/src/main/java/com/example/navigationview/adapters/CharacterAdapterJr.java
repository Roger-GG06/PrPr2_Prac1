package com.example.navigationview.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.navigationview.R;
import com.example.navigationview.models.Character;

import java.util.List;

public class CharacterAdapterJr extends RecyclerView.Adapter<CharacterAdapterJr.ViewHolder>{

    private List<Character> characters;
    private OnCharacterClickListener listener;

    public interface OnCharacterClickListener {
        void onCharacterClick(Character character);
    }


    public CharacterAdapterJr(List<Character> characters, OnCharacterClickListener listener) {
        this.characters = characters;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CharacterAdapterJr.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_character, parent, false);
        return new CharacterAdapterJr.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CharacterAdapterJr.ViewHolder holder, int position) {
        Character character = characters.get(position);
        holder.nameTextView.setText(character.getName());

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
        TextView nameTextView;
        ImageView imageView;

        public ViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.tvItemChar);
            imageView = view.findViewById(R.id.ivItemChar);
        }
    }

    public void addCharacters(List<Character> newCharacters) {
        int startPosition = this.characters.size();
        this.characters.addAll(newCharacters);
        notifyItemRangeInserted(startPosition, newCharacters.size());
    }
}
