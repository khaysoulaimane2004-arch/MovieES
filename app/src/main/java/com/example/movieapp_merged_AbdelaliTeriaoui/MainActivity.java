package com.example.movieapp_merged_AbdelaliTeriaoui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Modification 1 : Favoris (via MyMovieAdapter + FavoritesManager)
 * Modification 2 : Dark Mode toggle dans la Toolbar
 * Modification 3 : Rating + vote count récupérés depuis TMDB
 */
public class MainActivity extends AppCompatActivity {

    private static final String TMDB_API_KEY = "00cb9ff5a87b4e176a4a67d4ac5c3a6a";
    private static final String BASE_URL = "https://api.themoviedb.org/3/movie/popular";
    private static final String TAG = "MainActivity";

    private RecyclerView recyclerView;
    private MyMovieAdapter myMovieAdapter;
    private EditText searchEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Modification 2 : Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        searchEditText = findViewById(R.id.editTextSearch);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fetchMovies();

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (myMovieAdapter != null) {
                    myMovieAdapter.getFilter().filter(s);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchMovies() {
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = BASE_URL + "?api_key=" + TMDB_API_KEY;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
            response -> {
                try {
                    JSONArray results = response.getJSONArray("results");
                    MyMovieData[] movies = new MyMovieData[results.length()];
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject obj = results.getJSONObject(i);
                        int id = obj.getInt("id");
                        String title = obj.getString("title");
                        String releaseDate = obj.getString("release_date");
                        String imageUrl = obj.getString("poster_path");
                        // Modification 3 : récupérer vote_average et vote_count
                        double voteAverage = obj.getDouble("vote_average");
                        int voteCount = obj.getInt("vote_count");
                        movies[i] = new MyMovieData(id, title, releaseDate, imageUrl, voteAverage, voteCount);
                    }
                    myMovieAdapter = new MyMovieAdapter(movies, MainActivity.this);
                    recyclerView.setAdapter(myMovieAdapter);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            },
            error -> Log.e(TAG, "Volley error: " + error.getMessage())
        );
        queue.add(request);
    }

    // Modification 2 : Menu Dark Mode
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        // Update icon based on current mode
        int nightMode = AppCompatDelegate.getDefaultNightMode();
        MenuItem item = menu.findItem(R.id.action_dark_mode);
        if (nightMode == AppCompatDelegate.MODE_NIGHT_YES) {
            item.setTitle("☀️ Mode Clair");
        } else {
            item.setTitle("🌙 Mode Sombre");
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_dark_mode) {
            // Toggle dark/light mode
            int current = AppCompatDelegate.getDefaultNightMode();
            if (current == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
