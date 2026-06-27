package com.example.navigationview.models;

import java.util.List;

public class EpisodeResponse {
    private Info info;
    private List<Episode> results;
    public List<Episode> getResults() { return results; }
    public Info getInfo() { return info; }
}
