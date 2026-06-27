package com.example.navigationview.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.navigationview.R;
import com.example.navigationview.models.Episode;

import java.util.List;

public class EpisodeAdapter extends RecyclerView.Adapter<EpisodeAdapter.ViewHolder> {
    private List<Episode> episodes;
    private OnEpisodeClickListener listener;

    public interface OnEpisodeClickListener {
        void onEpisodeClick(Episode episode);
    }

    public EpisodeAdapter(List<Episode> episodes, OnEpisodeClickListener listener) {
        this.episodes = episodes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_episode, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Episode episode = episodes.get(position);

        holder.nameTextView.setText(episode.getName());
        holder.codeTextView.setText(episode.getEpisode());
        holder.dateTextView.setText(episode.getAir_date());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEpisodeClick(episode);
            }
        });
    }

    @Override
    public int getItemCount() {
        return episodes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, codeTextView, dateTextView;

        public ViewHolder(View view) {
            super(view);

            nameTextView = view.findViewById(R.id.tvEpisodeName);
            codeTextView = view.findViewById(R.id.tvEpisodeCode);
            dateTextView = view.findViewById(R.id.tvEpisodeDate);
        }
    }

    public void addEpisodes(List<Episode> newEpisodes) {
        int startPosition = this.episodes.size();
        this.episodes.addAll(newEpisodes);
        notifyItemRangeInserted(startPosition, newEpisodes.size());
    }
}