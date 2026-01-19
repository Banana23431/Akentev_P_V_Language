package com.example.akentev_p_v_language;

public class Word {
    private Integer id;
    private String word;
    private String translation;
    private String language;
    private boolean studied;

    public Word(int id, String word, String translation, String language) {
        this.id = id;
        this.word = word;
        this.translation = translation;
        this.language = language;
        this.studied = studied;
    }

    public int getId(){
        return id;
    }
    public String getWord() {
        return word;
    }

    public String getTranslation() {
        return translation;
    }

    public String getLanguage() {
        return language;
    }
    public boolean isStudied() { return studied; }
}