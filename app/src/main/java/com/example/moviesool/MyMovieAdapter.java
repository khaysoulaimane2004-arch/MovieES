package com.example.moviesool;

import android.content.Context;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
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

public class MyMovieAdapter extends RecyclerView.Adapter<MyMovieAdapter.ViewHolder> implements Filterable {

    private MyMovieData[] originalMovieData;
    private List<MyMovieData> filteredMovieData;
    private final Context context;
    private final FavoritesManager favoritesManager;
    private final ContentMaskManager maskManager;

    public MyMovieAdapter(MyMovieData[] myMovieData, Context context, ContentMaskManager maskManager) {
        this.originalMovieData = myMovieData;
        this.context = context;
        this.favoritesManager = new FavoritesManager(context);
        this.maskManager = maskManager;
        // Build the initial filtered list, respecting Safe Mode from the start
        this.filteredMovieData = buildFilteredList(Arrays.asList(myMovieData));
    }

    /**
     * Filters out adult movies when Safe Mode is on, instead of hiding them
     * at the view level (which corrupts RecyclerView recycling).
     */
    private List<MyMovieData> buildFilteredList(List<MyMovieData> source) {
        List<MyMovieData> result = new ArrayList<>();
        for (MyMovieData m : source) {
            if (!maskManager.shouldHideMovie(m.isAdult())) {
                result.add(m);
            }
        }
        return result;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_movie_item_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final MyMovieData movie = filteredMovieData.get(position);

        // Restore full visibility (RecyclerView recycles views — always reset state)
        holder.itemView.setVisibility(View.VISIBLE);

        holder.textViewName.setText(movie.getMovieName());
        holder.textViewDate.setText(movie.getMovieDate());
        holder.textRating.setText(String.format(Locale.getDefault(), "%.1f ⭐", movie.getVoteAverage()));
        holder.textVotes.setText(String.format(Locale.getDefault(), "(%,d votes)", movie.getVoteCount()));

        boolean shouldMask = maskManager.shouldMaskImage(movie.isAdult());

        if (shouldMask) {
            int level = maskManager.getMaskLevel();
            if (level == ContentMaskManager.LEVEL_BLACKOUT) {
                holder.movieImage.setColorFilter(new ColorMatrixColorFilter(new float[]{
                    0,0,0,0,0,  0,0,0,0,0,  0,0,0,0,0,  0,0,0,1,0
                }));
            } else {
                // LEVEL_BLUR: desaturate
                ColorMatrix cm = new ColorMatrix();
                cm.setSaturation(0f);
                holder.movieImage.setColorFilter(new ColorMatrixColorFilter(cm));
            }
            holder.maskLabel.setVisibility(View.VISIBLE);
        } else {
            holder.movieImage.clearColorFilter();
            holder.maskLabel.setVisibility(View.GONE);
        }

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movie.getMovieImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.movieImage);

        // Favorite button
        updateFavoriteIcon(holder.btnFavorite, movie.getMovieId());
        holder.btnFavorite.setOnClickListener(v -> {
            favoritesManager.toggleFavorite(movie.getMovieId());
            updateFavoriteIcon(holder.btnFavorite, movie.getMovieId());
            String msg = favoritesManager.isFavorite(movie.getMovieId())
                    ? "⭐ Added to favorites" : "Removed from favorites";
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movie.getMovieId());
            context.startActivity(intent);
        });
    }

    private void updateFavoriteIcon(ImageButton btn, int movieId) {
        btn.setImageResource(favoritesManager.isFavorite(movieId)
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);
    }

    @Override
    public int getItemCount() { return filteredMovieData.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView textViewName, textViewDate, textRating, textVotes, maskLabel;
        ImageButton btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage   = itemView.findViewById(R.id.imageview);
            textViewName = itemView.findViewById(R.id.textName);
            textViewDate = itemView.findViewById(R.id.textdate);
            textRating   = itemView.findViewById(R.id.textRating);
            textVotes    = itemView.findViewById(R.id.textVotes);
            btnFavorite  = itemView.findViewById(R.id.btnFavorite);
            maskLabel    = itemView.findViewById(R.id.textMaskLabel);
        }
    }

    @Override
    public Filter getFilter() { return movieFilter; }

    private final Filter movieFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> base = Arrays.asList(originalMovieData);
            List<MyMovieData> list;
            if (constraint == null || constraint.length() == 0) {
                list = buildFilteredList(base);
            } else {
                String pattern = constraint.toString().toLowerCase(Locale.getDefault()).trim();
                List<MyMovieData> matched = new ArrayList<>();
                for (MyMovieData m : base) {
                    if (m.getMovieName().toLowerCase(Locale.getDefault()).contains(pattern)) {
                        matched.add(m);
                    }
                }
                list = buildFilteredList(matched);
            }
            FilterResults r = new FilterResults();
            r.values = list;
            return r;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredMovieData.clear();
            filteredMovieData.addAll((List<MyMovieData>) results.values);
            notifyDataSetChanged();
        }
    };
}
