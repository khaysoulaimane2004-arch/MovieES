package com.example.movieapp_merged_AbdelaliTeriaoui;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

/**
 * Modification 1 : Système de Favoris
 * Gère la persistance des films favoris via SharedPreferences.
 */
public class FavoritesManager {

    private static final String PREFS_NAME = "movie_favorites";
    private static final String KEY_FAVORITES = "favorites_ids";

    private final SharedPreferences prefs;

    public FavoritesManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isFavorite(int movieId) {
        Set<String> favorites = prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
        return favorites.contains(String.valueOf(movieId));
    }

    public void toggleFavorite(int movieId) {
        Set<String> favorites = new HashSet<>(prefs.getStringSet(KEY_FAVORITES, new HashSet<>()));
        String idStr = String.valueOf(movieId);
        if (favorites.contains(idStr)) {
            favorites.remove(idStr);
        } else {
            favorites.add(idStr);
        }
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply();
    }

    public Set<String> getAllFavorites() {
        return prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
    }
}
