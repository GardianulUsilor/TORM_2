package com.example.rebuild.ejb.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "card")
@NamedQuery(name = "Card.findAll", query = "SELECT c FROM Card c")
public class Card implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int cardId;

    @Column(name = "userId")
    private int userId;
    @Column(name = "cardTitle")
    private String cardTitle;
    @Column(name = "cardContent")
    private String cardContent;
    @Column(name = "imageUrl")
    private String imageUrl;

    public Card() {
    }

    public Card(int userId, String cardTitle, String cardContent) {
        this.userId = userId;
        this.cardTitle = cardTitle;
        this.cardContent = cardContent;
    }

    public Card(String title, String content, int userId) {
        this.userId = userId;
        this.cardTitle = title;
        this.cardContent = content;
    }

    public Card(String title, String content, int userId, String imageUrl) {
        this.userId = userId;
        this.cardTitle = title;
        this.cardContent = content;
        this.imageUrl = imageUrl;
    }

    public int getCardId() {
        return cardId;
    }

    public void setCardId(int cardId) {
        this.cardId = cardId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCardTitle() {
        return cardTitle;
    }

    public void setCardTitle(String cardTitle) {
        this.cardTitle = cardTitle;
    }

    public String getCardContent() {
        return cardContent;
    }

    public void setCardContent(String cardContent) {
        this.cardContent = cardContent;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

}
