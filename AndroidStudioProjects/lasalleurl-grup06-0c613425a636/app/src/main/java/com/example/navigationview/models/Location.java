package com.example.navigationview.models;

import java.util.List;

public class Location {
    private int id;
    private String  name;
    private String type;
    private String dimension;
    private List<String> residents;
    private String url;
    private String created;

    public String getType() {
        return type;
    }

    public String getCreated() {
        return created;
    }

    public String getUrl() {
        return url;
    }

    public List<String> getResidents() {
        return residents;
    }

    public int getId() {
        return id;
    }

    public String getDimension() {
        return dimension;
    }

    public String getName() {
        return name;
    }

}
