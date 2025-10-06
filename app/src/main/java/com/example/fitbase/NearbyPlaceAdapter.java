package com.example.fitbase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// RecyclerView.Adapter to bind and display a list of NearbyPlace objects
public class NearbyPlaceAdapter extends RecyclerView.Adapter<NearbyPlaceAdapter.ViewHolder> {

    // List holding the data for nearby places
    private final List<NearbyPlace> nearbyPlaceList;

    // Constructor to initialize adapter with data
    public NearbyPlaceAdapter(List<NearbyPlace> nearbyPlaceList) {
        this.nearbyPlaceList = nearbyPlaceList;
    }

    @NonNull
    @Override
    public NearbyPlaceAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each item in the RecyclerView
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_nearby_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NearbyPlaceAdapter.ViewHolder holder, int position) {
        // Get the current NearbyPlace item
        NearbyPlace place = nearbyPlaceList.get(position);

        // Bind the place's name and address to the respective TextViews
        holder.nameTextView.setText(place.getName());
        holder.addressTextView.setText(place.getAddress());
    }

    @Override
    public int getItemCount() {
        // Return total number of items to display
        return nearbyPlaceList.size();
    }

    // ViewHolder class to cache and reuse views for better performance
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, addressTextView;

        public ViewHolder(View itemView) {
            super(itemView);
            // Reference to the TextViews inside the item layout
            nameTextView = itemView.findViewById(R.id.placeName);
            addressTextView = itemView.findViewById(R.id.placeAddress);
        }
    }
}
