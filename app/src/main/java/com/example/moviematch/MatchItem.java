package com.example.moviematch;

public class MatchItem {
    private String room_id;
    private String movie_id;
    private int likes_count;
    private String title;
    private int year;
    private double rating;
    private String poster_url;

    public String getTitle() { return title; }
    public String getYear() { return String.valueOf(year); }
    public double getRating() { return rating; }
    public String getPosterUrl() { return poster_url; }
    public int getLikesCount() { return likes_count; }
}