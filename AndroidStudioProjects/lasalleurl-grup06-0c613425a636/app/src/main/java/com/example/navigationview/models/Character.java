package com.example.navigationview.models;

import java.io.Serializable;
import java.util.List;

public class Character implements Serializable {
    private int id;
    private String name;
    private String status;
    private String species;
    private String type;
    private String gender;
    private origin origin;
    private locationJr location;
    private String image;
    private List<String> episode;
    private String url;
    private String created;

    public Character() {}

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getEpisode() {
        return episode;
    }

    public locationJr getLocation() {
        return location;
    }
    public origin getOrigin() {
        return origin;
    }

    public String getGender() {
        return gender;
    }

    public String getImage() {
        return image;
    }

    public String getSpecies() {
        return species;
    }

    public String getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public String getCreated() {
        return created;
    }

    public String getUrl() {
        return url;
    }

}