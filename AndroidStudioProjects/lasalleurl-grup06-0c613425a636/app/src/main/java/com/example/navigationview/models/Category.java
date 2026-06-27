package com.example.navigationview.models;

public class Category {
    private String slug;
    private String name;

    public Category(){

    }

    public Category(String slug, String name) {
        this.slug = slug;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
}