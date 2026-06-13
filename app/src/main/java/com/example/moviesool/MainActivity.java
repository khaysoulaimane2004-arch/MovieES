package com.example.moviesool;

import android.content.Intent;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    // Single source of truth — key is defined in app/build.gradle.kts as buildConfigField
    private static final String TMDB_API_KEY = BuildConfig.TMDB_API_KEY;
    private static final String BASE_URL = "https://api.themoviedb.org/3/movie/popular";
    private static final String TAG = "MovieSool";

    private RecyclerView recyclerView;
    private MyMovieAdapter myMovieAdapter;
    private EditText searchEditText;
    private ContentMaskManager maskManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        maskManager = new ContentMaskManager(this);

        searchEditText = findViewById(R.id.editTextSearch);
        recyclerView   = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton chatFab = findViewById(R.id.fabChatbot);
        chatFab.setOnClickListener(v ->
            startActivity(new Intent(this, ChatbotActivity.class)));

        fetchMovies();

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (myMovieAdapter != null) myMovieAdapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (myMovieAdapter != null) myMovieAdapter.notifyDataSetChanged();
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
                        int id          = obj.getInt("id");
                        String title    = obj.getString("title");
                        String date     = obj.optString("release_date", "N/A");
                        String image    = obj.optString("poster_path", "");
                        double rating   = obj.optDouble("vote_average", 0.0);
                        int votes       = obj.optInt("vote_count", 0);
                        boolean isAdult = obj.optBoolean("adult", false);
                        movies[i] = new MyMovieData(id, title, date, image, rating, votes, isAdult);
                    }
                    myMovieAdapter = new MyMovieAdapter(movies, MainActivity.this, maskManager);
                    recyclerView.setAdapter(myMovieAdapter);
                } catch (JSONException e) {
                    Log.e(TAG, "JSON parse error: " + e.getMessage());
                }
            },
            error -> Log.e(TAG, "Volley error: " + error.getMessage())
        );
        queue.add(request);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        int nightMode = AppCompatDelegate.getDefaultNightMode();
        MenuItem darkItem = menu.findItem(R.id.action_dark_mode);
        darkItem.setTitle(nightMode == AppCompatDelegate.MODE_NIGHT_YES ? "☀️ Light Mode" : "🌙 Dark Mode");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_dark_mode) {
            int current = AppCompatDelegate.getDefaultNightMode();
            AppCompatDelegate.setDefaultNightMode(
                current == AppCompatDelegate.MODE_NIGHT_YES
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES);
            return true;
        }
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_chatbot) {
            startActivity(new Intent(this, ChatbotActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
