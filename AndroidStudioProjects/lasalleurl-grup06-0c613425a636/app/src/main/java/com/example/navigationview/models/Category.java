package com.example.navigationview.models;

public class Category {
    private String slug;
    private String name;

    public Category(String slug, String name) {
        this.slug = slug;
        this.name = name;
    }

    public String getName() {
        return name;
    }

}