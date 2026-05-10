package com.example.moviematch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MatchesActivity extends AppCompatActivity {
    private String currentRoomId;
    private RecyclerView rvMatches;
    private MatchesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.matches);

        // Получаем ID комнаты из SwipeActivity
        currentRoomId = getIntent().getStringExtra("ROOM_ID");

        rvMatches = findViewById(R.id.rv_matches);
        rvMatches.setLayoutManager(new LinearLayoutManager(this));

        // Кнопка НАЗАД (возвращает к свайпам)
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Кнопка ОСТАНОВИТЬ ПОИСК (выходит из комнаты)
        View btnFinishSearch = findViewById(R.id.btn_finish_search);

        if (btnFinishSearch != null) {
            btnFinishSearch.setOnClickListener(v -> {
                Toast.makeText(this, "Поиск завершен. Выходим из комнаты.", Toast.LENGTH_SHORT).show();

                // Перекидываем пользователя обратно на вкладку "Друзья" (в лобби)
                Intent intent = new Intent(this, FriendsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
        // Если мы в групповой комнате, загружаем мэтчи
        if (currentRoomId != null) {
            fetchMatchesFromDatabase();
        } else {
            Toast.makeText(this, "Одиночный режим. Совпадений нет.", Toast.LENGTH_SHORT).show();
        }
    }
    private void fetchMatchesFromDatabase() {
        SupabaseApi api = SupabaseClient.getClient().create(SupabaseApi.class);

        // Запрашиваем представление room_matches (формат PostgREST: eq.UUID)
        api.getRoomMatches("eq." + currentRoomId).enqueue(new Callback<List<MatchItem>>() {
            @Override
            public void onResponse(Call<List<MatchItem>> call, Response<List<MatchItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MatchItem> matches = response.body();

                    // 1. БЕЗОПАСНАЯ проверка текста
                    TextView tvMatchCount = findViewById(R.id.tv_match_count);
                    if (tvMatchCount != null) {
                        tvMatchCount.setText("Совпадения (" + matches.size() + ")");
                    } else {
                        Log.e("MovieMatch", "Элемент tv_match_count всё ещё не найден в XML!");
                    }

                    // 2. Установка адаптера
                    MatchesAdapter adapter = new MatchesAdapter(matches);
                    rvMatches.setAdapter(adapter);
                }
            }
                    // Обновляем UI (например, текст "Совпадения (3)")
                    //TextView tvMatchCount = findViewById(R.id.tv_match_count);
                    //tvMatchCount.setText("Совпадения (" + matches.size() + ")");
                    //TextView tvMatchCount = findViewById(R.id.tv_match_count);
                    //if (tvMatchCount != null) {
                    //    tvMatchCount.setText("Совпадения (" + matches.size() + ")");
                    //} else {
                    //    Log.e("MovieMatch", "Не найден tv_match_count на экране!");
                    //}

                    // Устанавливаем адаптер
            //adapter = new MatchesAdapter(matches);
            //rvMatches.setAdapter(adapter);

            //} else {
            //        Log.e("MovieMatch", "Ошибка загрузки мэтчей: " + response.code());
            //    }
            //}

            @Override
            public void onFailure(Call<List<MatchItem>> call, Throwable t) {
                Toast.makeText(MatchesActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }
}