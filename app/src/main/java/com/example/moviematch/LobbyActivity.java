package com.example.moviematch;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LobbyActivity extends AppCompatActivity {

    private String currentAccessCode;
    private String currentRoomUuid = null; // Настоящий UUID из базы
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lobby);

        ImageButton btnBack = findViewById(R.id.btn_back);
        TextView tvRoomCode = findViewById(R.id.tv_room_code);
        View btnCopy = findViewById(R.id.btn_copy_code);
        View btnStartSearch = findViewById(R.id.btn_start_search);

        // Достаем наш user_id
        SharedPreferences prefs = getSharedPreferences("MovieMatchPrefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);

        // Проверяем, передали ли нам код при входе
        currentAccessCode = getIntent().getStringExtra("ROOM_CODE");

        if (currentAccessCode == null || currentAccessCode.isEmpty()) {
            // МЫ СОЗДАТЕЛИ КОМНАТЫ
            currentAccessCode = generateRandomCode();
            createRoomInDatabase(currentAccessCode);
        } else {
            // МЫ ЗАШЛИ К ДРУГУ ПО КОДУ
            fetchRoomFromDatabase(currentAccessCode);
        }

        if (tvRoomCode != null) tvRoomCode.setText(currentAccessCode);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnCopy != null) {
            btnCopy.setOnClickListener(v -> {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Room Code", currentAccessCode);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Код скопирован!", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnStartSearch != null) {
            btnStartSearch.setOnClickListener(v -> {
                // Защита: не пускаем дальше, пока не получим UUID комнаты из базы
                if (currentRoomUuid == null) {
                    Toast.makeText(this, "Подождите, синхронизация комнаты...", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(this, "Поиск запущен!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, SwipeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                // ПЕРЕДАЕМ НАСТОЯЩИЙ UUID!
                intent.putExtra("ROOM_ID", currentRoomUuid);
                startActivity(intent);
                finish();
            });
        }

        setupCurrentUserSlot();
    }

    // --- Метод для Создателя ---
    private void createRoomInDatabase(String accessCode) {
        if (currentUserId == null) return;

        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);
        Room newRoom = new Room(currentUserId, accessCode, "ACTIVE");

        api.createRoom(newRoom).enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // Достаем сгенерированный UUID
                    currentRoomUuid = response.body().get(0).getRoomId();
                    Log.d("MovieMatch", "Комната создана! UUID: " + currentRoomUuid);
                } else {
                    Log.e("MovieMatch", "Ошибка создания: " + response.code());
                    Toast.makeText(LobbyActivity.this, "Ошибка сервера", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                Toast.makeText(LobbyActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Метод для Подключающегося Друга ---
    private void fetchRoomFromDatabase(String accessCode) {
        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);

        // Supabase ждет параметр в формате eq.ЗНАЧЕНИЕ
        api.getRoomByCode("eq." + accessCode).enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentRoomUuid = response.body().get(0).getRoomId();
                    Log.d("MovieMatch", "Комната найдена! UUID: " + currentRoomUuid);
                } else {
                    Toast.makeText(LobbyActivity.this, "Комната не найдена или неактивна", Toast.LENGTH_SHORT).show();
                    finish(); // Выкидываем из лобби, если код неверный
                }
            }

            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                Toast.makeText(LobbyActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Метод для настройки аватарки
    private void setupCurrentUserSlot() {
        View userSlot = findViewById(R.id.u1);
        if (userSlot != null) {
            View avatarBg = userSlot.findViewById(R.id.avatar_bg);
            TextView userName = userSlot.findViewById(R.id.user_name);
            TextView avatarInitials = userSlot.findViewById(R.id.avatar_initials);
            TextView adminBadge = userSlot.findViewById(R.id.admin_badge);

            if (userName != null) {
                userName.setText("Вы");
                userName.setTextColor(Color.WHITE);
                userName.setTypeface(null, Typeface.BOLD);
            }
            if (avatarBg != null) avatarBg.setBackgroundResource(R.drawable.bg_avatar_you);
            if (avatarInitials != null) {
                avatarInitials.setVisibility(View.VISIBLE);
                avatarInitials.setText("ВЫ");
            }
            if (adminBadge != null) adminBadge.setVisibility(View.VISIBLE);
        }
    }

    private String generateRandomCode() {
        Random random = new Random();
        int code = 10000 + random.nextInt(90000);
        return String.valueOf(code);
    }
}