package com.example.akentev_p_v_language;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.ViewHolder> {
    private final List<Word> words;
    private final OnWordClickListener listener;

    public WordAdapter(List<Word> words, OnWordClickListener listener) {
        this.words = words;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_word, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Word word = words.get(position);
        holder.word.setText(word.getWord());
        holder.translation.setText(word.getTranslation());
        holder.language.setText(word.getLanguage());
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteButtonClick(word));
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    public interface OnWordClickListener {
        void onDeleteButtonClick(Word word);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView word;
        TextView translation;
        TextView language;
        Button deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            word = itemView.findViewById(R.id.word);
            translation = itemView.findViewById(R.id.translation);
            language = itemView.findViewById(R.id.language); // Инициализация TextView для языка
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}