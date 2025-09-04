package com.example.biomap.entity;

public enum AnimalCategory {
    MAMMAL("哺乳類"),
    BIRD("鳥類"),
    REPTILE("爬行類"),
    AMPHIBIAN("兩棲類"),
    FISH("魚類"),
    INSECT("昆蟲類"),
    OTHER("其他");

    private final String displayName;

    AnimalCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
