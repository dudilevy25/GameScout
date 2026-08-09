package com.example.gamescout.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;
import com.google.gson.annotations.SerializedName;

@IgnoreExtraProperties
public class Game {
    private int id;
    private String title;
    private String thumbnail;
    @SerializedName("short_description")
    private String short_description;
    @SerializedName("game_url")
    private String game_url;
    private String genre;
    private String platform;
    private String publisher;
    private String developer;
    @SerializedName("release_date")
    private String release_date;
    
    // Firestore specific fields
    private long addedAt;

    // Getters and Setters
    @PropertyName("gameId")
    public int getId() { return id; }
    @PropertyName("gameId")
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }
    
    public String getShort_description() { return short_description; }
    public void setShort_description(String short_description) { this.short_description = short_description; }
    
    public String getGame_url() { return game_url; }
    public void setGame_url(String game_url) { this.game_url = game_url; }
    
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    
    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }
    
    @PropertyName("releaseDate")
    public String getRelease_date() { return release_date; }
    @PropertyName("releaseDate")
    public void setRelease_date(String release_date) { this.release_date = release_date; }

    @PropertyName("addedAt")
    public long getAddedAt() { return addedAt; }
    @PropertyName("addedAt")
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }
}
