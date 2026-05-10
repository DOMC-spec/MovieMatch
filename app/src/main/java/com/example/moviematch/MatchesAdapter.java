package com.example.moviematch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// Библиотека Glide нужна для красивой и плавной загрузки картинок по URL
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

public class MatchesAdapter extends RecyclerView.Adapter<MatchesAdapter.MatchViewHolder> {

    private List<MatchItem> matches;

    public MatchesAdapter(List<MatchItem> matches) {
        this.matches = matches;
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Подключаем наш сверстанный макет карточки
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match_card, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        MatchItem match = matches.get(position);

        // Устанавливаем текстовые данные
        holder.tvTitle.setText(match.getTitle());
        holder.tvYear.setText(match.getYear());
        holder.tvRating.setText("★ " + match.getRating());

        // Показываем количество совпадений (лайков)
        holder.tvLikesCount.setText(match.getLikesCount() + " совпадения");

        // Загружаем постер фильма
        if (match.getPosterUrl() != null && !match.getPosterUrl().isEmpty()) {
            // Используем Glide для загрузки картинки
            Glide.with(holder.itemView.getContext())
                    .load(match.getPosterUrl())
                    .placeholder(R.drawable.bg_poster_placeholder) // Показываем заглушку, пока грузится
                    .error(R.drawable.bg_poster_placeholder)       // Показываем заглушку при ошибке
                    .into(holder.ivPoster);
        } else {
            // Если ссылки нет, ставим заглушку сразу
            holder.ivPoster.setImageResource(R.drawable.bg_poster_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return matches != null ? matches.size() : 0;
    }

    // Внутренний класс, который "держит" ссылки на элементы интерфейса карточки
    static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvYear, tvRating, tvLikesCount;
        ImageView ivPoster;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            // Привязываем переменные к тем ID, которые мы прописали в item_match_card.xml
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvYear = itemView.findViewById(R.id.tv_year);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvLikesCount = itemView.findViewById(R.id.tv_likes_count);
            ivPoster = itemView.findViewById(R.id.iv_poster);
        }
    }
}