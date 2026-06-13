package com.example.moviesool;

public class MyMovieData {

    private String movieName;
    private String movieDate;
    private String movieImage;
    private String movieDescription;
    private int movieId;
    private double voteAverage;
    private int voteCount;
    private boolean isAdult;

    public MyMovieData(int id, String title, String releaseDate, String imageUrl,
                       double voteAverage, int voteCount, boolean isAdult) {
        this.movieId    = id;
        this.movieName  = title;
        this.movieDate  = releaseDate;
        this.movieImage = imageUrl;
        this.voteAverage = voteAverage;
        this.voteCount   = voteCount;
        this.isAdult     = isAdult;
    }

    public int    getMovieId()          { return movieId; }
    public String getMovieName()        { return movieName; }
    public String getMovieDate()        { return movieDate; }
    public String getMovieImage()       { return movieImage; }
    public String getMovieDescription() { return movieDescription; }
    public double getVoteAverage()      { return voteAverage; }
    public int    getVoteCount()        { return voteCount; }
    public boolean isAdult()            { return isAdult; }

    public void setMovieName(String n)        { this.movieName = n; }
    public void setMovieDate(String d)        { this.movieDate = d; }
    public void setMovieImage(String i)       { this.movieImage = i; }
    public void setMovieDescription(String d) { this.movieDescription = d; }
    public void setMovieId(int id)            { this.movieId = id; }
    public void setVoteAverage(double v)      { this.voteAverage = v; }
    public void setVoteCount(int c)           { this.voteCount = c; }
    public void setAdult(boolean adult)       { this.isAdult = adult; }
}
