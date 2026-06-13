package com.example.movieapp_merged_AbdelaliTeriaoui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Modification 1 : Favoris intégrés avec FavoritesManager
 * Modification 3 : Affichage de la note (rating) et nombre de votes
 */
public class MyMovieAdapter extends RecyclerView.Adapter<MyMovieAdapter.ViewHolder> implements Filterable {

    private MyMovieData[] originalMovieData;
    private List<MyMovieData> filteredMovieData;
    private Context context;
    private FavoritesManager favoritesManager;

    public MyMovieAdapter(MyMovieData[] myMovieData, Context context) {
        this.originalMovieData = myMovieData;
        this.filteredMovieData = new ArrayList<>(Arrays.asList(myMovieData));
        this.context = context;
        this.favoritesManager = new FavoritesManager(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.activity_movie_item_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final MyMovieData movieData = filteredMovieData.get(position);

        // Title & Date
        holder.textViewName.setText(movieData.getMovieName());
        holder.textViewDate.setText(movieData.getMovieDate());

        // Modification 3 : Rating display
        String ratingText = String.format(Locale.getDefault(), "%.1f", movieData.getVoteAverage());
        holder.textRating.setText(ratingText);
        holder.textVotes.setText(String.format(Locale.getDefault(), "(%,d votes)", movieData.getVoteCount()));

        // Load poster with Glide
        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movieData.getMovieImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.movieImage);

        // Modification 1 : Favorite button state
        updateFavoriteIcon(holder.btnFavorite, movieData.getMovieId());

        holder.btnFavorite.setOnClickListener(v -> {
            favoritesManager.toggleFavorite(movieData.getMovieId());
            updateFavoriteIcon(holder.btnFavorite, movieData.getMovieId());
            String msg = favoritesManager.isFavorite(movieData.getMovieId())
                    ? "⭐ Ajouté aux favoris"
                    : "Retiré des favoris";
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        });

        // Click → MovieDetailActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movieData.getMovieId());
            context.startActivity(intent);
        });
    }

    private void updateFavoriteIcon(ImageButton btn, int movieId) {
        if (favoritesManager.isFavorite(movieId)) {
            btn.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            btn.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }

    @Override
    public int getItemCount() {
        return filteredMovieData.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView textViewName;
        TextView textViewDate;
        TextView textRating;
        TextView textVotes;
        ImageButton btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage = itemView.findViewById(R.id.imageview);
            textViewName = itemView.findViewById(R.id.textName);
            textViewDate = itemView.findViewById(R.id.textdate);
            textRating = itemView.findViewById(R.id.textRating);
            textVotes = itemView.findViewById(R.id.textVotes);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }

    @Override
    public Filter getFilter() {
        return movieFilter;
    }

    private final Filter movieFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(Arrays.asList(originalMovieData));
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (MyMovieData movie : originalMovieData) {
                    if (movie.getMovieName().toLowerCase().contains(filterPattern)) {
                        filteredList.add(movie);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredMovieData.clear();
            filteredMovieData.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };
}
