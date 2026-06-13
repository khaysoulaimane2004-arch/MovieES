package com.example.movieapp_merged_AbdelaliTeriaoui;
import android.content.res.Configuration;
import android.os.Bundle;
import android.webkit.WebView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class VideoPlayer extends AppCompatActivity {
    private WebView webView;
    private String videoUrl;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_video_play);
        // Get the video URL from the intent
        videoUrl = getIntent().getStringExtra("videoUrl");
        // Initialize the WebView
        webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        // Load the video URL in the WebView
        webView.loadUrl(videoUrl);
    }
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Adjust the layout or configuration of your WebView here
        if (webView != null) {
            webView.loadUrl(videoUrl);
        }
    }}