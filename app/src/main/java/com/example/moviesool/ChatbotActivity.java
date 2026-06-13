package com.example.moviesool;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatbotActivity extends AppCompatActivity {

    // Same key as the rest of the app
    private static final String TMDB_API_KEY = BuildConfig.TMDB_API_KEY;
    private static final String TMDB_SEARCH_URL  = "https://api.themoviedb.org/3/search/movie";
    private static final String TMDB_POPULAR_URL = "https://api.themoviedb.org/3/movie/popular";

    private RecyclerView chatRecyclerView;
    private ChatMessageAdapter chatAdapter;
    private List<ChatMessage> messages;
    private EditText inputEditText;
    private ImageButton sendButton;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        Toolbar toolbar = findViewById(R.id.chatToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🤖 Movie Assistant");
        }

        requestQueue = Volley.newRequestQueue(this);
        messages     = new ArrayList<>();
        chatAdapter  = new ChatMessageAdapter(messages);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        inputEditText = findViewById(R.id.chatInput);
        sendButton    = findViewById(R.id.sendButton);
        progressBar   = findViewById(R.id.chatProgress);

        addBotMessage("👋 Hi! I'm your Movie Sool assistant.\n\nYou can ask me things like:\n• \"Recommend a comedy\"\n• \"Find movies about space\"\n• \"What are popular movies?\"\n• \"Movies with high ratings\"");

        sendButton.setOnClickListener(v -> {
            String userText = inputEditText.getText().toString().trim();
            if (!userText.isEmpty()) {
                handleUserInput(userText);
                inputEditText.setText("");
            }
        });
    }

    private void handleUserInput(String text) {
        addUserMessage(text);
        progressBar.setVisibility(View.VISIBLE);
        String lower = text.toLowerCase(Locale.getDefault());

        if (lower.contains("popular") || lower.contains("trending") || lower.contains("top")) {
            fetchPopularMovies();
        } else if (lower.contains("help") || lower.contains("what can you")) {
            progressBar.setVisibility(View.GONE);
            addBotMessage("I can help you:\n• 🔍 Search movies by title or genre keyword\n• 📈 Show popular / trending movies\n• ⭐ Find top-rated films\n• 🎭 Recommend by mood (action, comedy, drama...)\n\nJust type what you're looking for!");
        } else if (lower.contains("hi") || lower.contains("hello") || lower.contains("hey")) {
            progressBar.setVisibility(View.GONE);
            addBotMessage("Hey there! 🎬 What kind of movie are you in the mood for today?");
        } else {
            searchMovies(text);
        }
    }

    private void fetchPopularMovies() {
        String url = TMDB_POPULAR_URL + "?api_key=" + TMDB_API_KEY + "&page=1";
        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
            response -> {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONArray results = response.getJSONArray("results");
                    StringBuilder sb = new StringBuilder("🔥 Here are some popular movies right now:\n\n");
                    int count = Math.min(5, results.length());
                    for (int i = 0; i < count; i++) {
                        JSONObject m = results.getJSONObject(i);
                        String title  = m.optString("title", "Unknown");
                        double rating = m.optDouble("vote_average", 0.0);
                        String date   = m.optString("release_date", "N/A");
                        sb.append(String.format(Locale.getDefault(),
                                "%d. %s\n   ⭐ %.1f | 📅 %s\n\n", i + 1, title, rating, date));
                    }
                    sb.append("Tap any movie in the main list to see details!");
                    addBotMessage(sb.toString());
                } catch (JSONException e) {
                    addBotMessage("Sorry, I couldn't fetch movie data right now. Try again later.");
                }
            },
            error -> {
                progressBar.setVisibility(View.GONE);
                addBotMessage("⚠️ Network error. Please check your connection and try again.");
            });
        requestQueue.add(req);
    }

    private void searchMovies(String query) {
        String encodedQuery = query.replace(" ", "%20");
        String url = TMDB_SEARCH_URL + "?api_key=" + TMDB_API_KEY + "&query=" + encodedQuery;
        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
            response -> {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONArray results = response.getJSONArray("results");
                    if (results.length() == 0) {
                        addBotMessage("🤔 I couldn't find movies matching \"" + query + "\". Try a different keyword!");
                        return;
                    }
                    StringBuilder sb = new StringBuilder("🎬 Here's what I found for \"" + query + "\":\n\n");
                    int count = Math.min(5, results.length());
                    for (int i = 0; i < count; i++) {
                        JSONObject m = results.getJSONObject(i);
                        String title   = m.optString("title", "Unknown");
                        double rating  = m.optDouble("vote_average", 0.0);
                        String date    = m.optString("release_date", "N/A");
                        String overview = m.optString("overview", "");
                        String shortOverview = overview.length() > 80 ? overview.substring(0, 80) + "…" : overview;
                        sb.append(String.format(Locale.getDefault(),
                                "%d. %s\n   ⭐ %.1f | 📅 %s\n   %s\n\n", i + 1, title, rating, date, shortOverview));
                    }
                    addBotMessage(sb.toString());
                } catch (JSONException e) {
                    addBotMessage("Something went wrong processing movie data.");
                }
            },
            error -> {
                progressBar.setVisibility(View.GONE);
                addBotMessage("⚠️ Network error while searching. Please try again.");
            });
        requestQueue.add(req);
    }

    private void addUserMessage(String text) {
        messages.add(new ChatMessage(text, ChatMessage.TYPE_USER));
        chatAdapter.notifyItemInserted(messages.size() - 1);
        chatRecyclerView.scrollToPosition(messages.size() - 1);
    }

    private void addBotMessage(String text) {
        messages.add(new ChatMessage(text, ChatMessage.TYPE_BOT));
        chatAdapter.notifyItemInserted(messages.size() - 1);
        chatRecyclerView.scrollToPosition(messages.size() - 1);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
