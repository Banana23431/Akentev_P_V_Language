package com.example.akentev_p_v_language;

import java.util.List;

public class Category {
    private int id;
    private String name;
    private List<Word> words;


    public Category(int id, String name, List<Word> words) {
        this.id = id;
        this.name = name;
        this.words = words;
    }


    public int getId() { return id; }
    public String getName() { return name; }
    public List<Word> getWords() { return words; }
}