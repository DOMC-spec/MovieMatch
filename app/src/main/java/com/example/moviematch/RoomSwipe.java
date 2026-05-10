package com.example.moviematch;

public class RoomSwipe {
    private String room_id;
    private String user_id;
    private String movie_id;
    private boolean is_liked;

    public RoomSwipe(String room_id, String user_id, String movie_id, boolean is_liked) {
        this.room_id = room_id;
        this.user_id = user_id;
        this.movie_id = movie_id;
        this.is_liked = is_liked;
    }

}