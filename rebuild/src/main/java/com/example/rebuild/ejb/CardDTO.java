package com.example.rebuild.ejb;

import java.io.Serializable;

public class CardDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String content;
    private int userId;
    private String imageUrl;

    public CardDTO(int id, String title, String content, int userId, String imageUrl) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.userId = userId;
        this.imageUrl = imageUrl;
    }

    // Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
