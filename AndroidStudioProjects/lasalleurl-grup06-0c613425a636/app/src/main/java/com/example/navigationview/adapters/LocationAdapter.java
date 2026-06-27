package com.example.navigationview.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.navigationview.R;
import com.example.navigationview.models.Location;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder>{
    private List<Location> locations;

    public LocationAdapter(List<Location> locations){
        this.locations = locations;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.location_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Location location = locations.get(position);
        holder.nameTextView.setText(location.getName());
        holder.typeTextView.setText(location.getType());
        holder.dimensionTextView.setText(location.getDimension());
        holder.residentsTextView.setText(String.valueOf(location.getResidents().size()));

    }

    @Override
    public int getItemCount() { return locations.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, typeTextView, dimensionTextView,residentsTextView;

        public ViewHolder(View view) {
            super(view);
            typeTextView = view.findViewById(R.id.tvType);
            nameTextView = view.findViewById(R.id.tvName);
            dimensionTextView = view.findViewById(R.id.tvLocation);
            residentsTextView = view.findViewById(R.id.tvPersons);
        }
    }
}
