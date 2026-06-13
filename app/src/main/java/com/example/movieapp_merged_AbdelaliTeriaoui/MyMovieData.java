package com.example.movieapp_merged_AbdelaliTeriaoui;

public class MyMovieData {

    private String movieName;
    private String movieDate;
    private String movieImage;
    private String movieDescription;
    private int movieId;
    private double voteAverage;
    private int voteCount;

    public MyMovieData(int id, String title, String releaseDate, String imageUrl, double voteAverage, int voteCount) {
        this.movieId = id;
        this.movieName = title;
        this.movieDate = releaseDate;
        this.movieImage = imageUrl;
        this.voteAverage = voteAverage;
        this.voteCount = voteCount;
    }

    public int getMovieId() { return movieId; }
    public String getMovieName() { return movieName; }
    public String getMovieDate() { return movieDate; }
    public String getMovieImage() { return movieImage; }
    public String getMovieDescription() { return movieDescription; }
    public double getVoteAverage() { return voteAverage; }
    public int getVoteCount() { return voteCount; }

    public void setMovieName(String movieName) { this.movieName = movieName; }
    public void setMovieDate(String movieDate) { this.movieDate = movieDate; }
    public void setMovieImage(String movieImage) { this.movieImage = movieImage; }
    public void setMovieDescription(String movieDescription) { this.movieDescription = movieDescription; }
    public void setMovieId(int movieId) { this.movieId = movieId; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }
    public void setVoteCount(int voteCount) { this.voteCount = voteCount; }
}
