package com.example.moviematch;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApi {
    // Этот запрос скачает все строки из таблицы "movies"
    @GET("movies")
    Call<List<MovieCard>> getMovies();

    // ПОЛУЧИТЬ пользователя по никнейму
    @GET("users")
    Call<List<User>> getUserByNickname(@Query("nickname") String nicknameQuery);

    // СОЗДАТЬ нового пользователя.
    // Заголовок "Prefer: return=representation" говорит серверу вернуть нам созданную строку,
    // чтобы мы могли получить сгенерированный базой user_id
    @POST("users")
    @Headers("Prefer: return=representation")
    Call<List<User>> createUser(@Body User user);

    // Сохранение фильма в личную библиотеку
   // @POST("user_library")
   // @Headers("Prefer: resolution=ignore-duplicates") // Защита от дублей
   // Call<Void> addToLibrary(@Body LibraryItem item);

    // --- ИЗМЕНЕННЫЙ МЕТОД (UPSERT) ---
    // resolution=merge-duplicates заставит БД обновить статус, если фильм уже был в библиотеке
    @POST("user_library?on_conflict=user_id,movie_id")
    @Headers("Prefer: resolution=merge-duplicates")
    Call<Void> upsertToLibrary(@Body LibraryItem item);

    // ПОЛУЧИТЬ библиотеку пользователя ВМЕСТЕ с данными фильмов (JOIN-запрос)
    @GET("user_library?select=*,movies(*)")
    Call<List<LibraryItemResponse>> getUserLibrary(@Query("user_id") String userIdQuery);

    // Сохранение свайпа в рамках комнаты
    @POST("room_swipes")
    Call<Void> addRoomSwipe(@Body RoomSwipe swipe);

    // СОЗДАТЬ комнату и ВЕРНУТЬ данные (чтобы получить сгенерированный room_id)
    @POST("rooms")
    @Headers("Prefer: return=representation")
    Call<List<Room>> createRoom(@Body Room room);

    // НАЙТИ комнату по access_code
    // PostgREST требует указывать оператор, например: access_code=eq.72587
    @GET("rooms")
    Call<List<Room>> getRoomByCode(@Query("access_code") String accessCodeQuery);

    // ПОЛУЧИТЬ СОВПАДЕНИЯ ДЛЯ КОМНАТЫ
    @GET("room_matches")
    Call<List<MatchItem>> getRoomMatches(@Query("room_id") String roomIdQuery);

    // Обновление статуса комнаты
    @PATCH("rooms")
    Call<Void> updateRoomStatus(@Query("room_id") String roomIdQuery, @Body Room updateData);}