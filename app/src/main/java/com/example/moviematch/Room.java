package com.example.moviematch;

public class Room {
    private String room_id;      // UUID (генерируется БД)
    private String host_user_id; // UUID создателя
    private String access_code;  // 5-значный код
    private String status;       // "ACTIVE" или "ARCHIVED"

    // Конструктор для создания комнаты
    public Room(String host_user_id, String access_code, String status) {
        this.host_user_id = host_user_id;
        this.access_code = access_code;
        this.status = status;
    }

    public String getRoomId() { return room_id; }
    public String getAccessCode() { return access_code; }
    public String getStatus() { return status; }
    public String getHostUserId() { return host_user_id; }
}