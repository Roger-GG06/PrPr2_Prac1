package com.example.navigationview.models;

import java.util.List;

public class LocationResponse {
    private Info info;
    private List<Location> results;
    public List<Location> getResults() { return results; }
    public Info getInfo() { return info; }
}
