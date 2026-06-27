package com.example.navigationview.models;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.List;

public class Episode implements Serializable {
    private int id;
    private String name;
    private String air_date;

    private String episode;
    private List<String> characters;
    private  String url;
    private String created;

    public String getName() {
        return name;
    }

    public String getCreated() {
        return created;
    }

    public int getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getAir_date() {
        return air_date;
    }

    public List<String> getCharacters() {
        return characters;
    }

    public String getEpisode() {
        return episode;
    }
}
