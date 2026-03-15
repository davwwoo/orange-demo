package com.movieticket.admin.model;

import java.io.Serializable;

public class Movie implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String genre;
    private int durationMinutes; // 时长，单位分钟
    private String description;
    private String posterUrl; // 海报图片URL

    public Movie(String id, String title, String genre, int durationMinutes, String description, String posterUrl) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.description = description;
        this.posterUrl = posterUrl;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    // Setters (用于编辑功能)
    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    @Override
    public String toString() {
        return "Movie{" +
               "id='" + id + '\'' +
               ", title='" + title + '\'' +
               ", genre='" + genre + '\'' +
               ", durationMinutes=" + durationMinutes +
               ", description='" + description + '\'' +
               ", posterUrl='" + posterUrl + '\'' +
               '}';
    }
}
