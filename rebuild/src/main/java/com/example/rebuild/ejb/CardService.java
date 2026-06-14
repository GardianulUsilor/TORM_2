package com.example.rebuild.ejb;

import com.example.rebuild.ejb.model.Card;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.stream.Collectors;

@Stateless
@LocalBean
public class CardService {
    @PersistenceContext
    private EntityManager entityManager;

    public CardService() {
    }

    // Insert a new card (memo)
    public void insertCard(String title, String content, int userId, String imageUrl) {
        entityManager.persist(new Card(title, content, userId, imageUrl));
    }

    // Retrieve all cards for a specific user
    public List<CardDTO> getCardsByUser(int userId) {
        List<Card> cards = entityManager.createQuery("SELECT c FROM Card c WHERE c.userId = :userId", Card.class)
                .setParameter("userId", userId)
                .getResultList();
        return cards.stream()
                .map(card -> new CardDTO(card.getCardId(), card.getCardTitle(), card.getCardContent(), card.getUserId(),
                        card.getImageUrl()))
                .collect(Collectors.toList());
    }

    // Retrieve a single card by ID
    public CardDTO getCardById(int cardId) {
        Card card = entityManager.find(Card.class, cardId);
        return card != null
                ? new CardDTO(card.getCardId(), card.getCardTitle(), card.getCardContent(), card.getUserId(),
                        card.getImageUrl())
                : null;
    }

    // Update a card's content
    public void updateCard(int cardId, String title, String content) {
        Card card = entityManager.find(Card.class, cardId);
        if (card != null) {
            card.setCardTitle(title);
            card.setCardContent(content);
            entityManager.merge(card);
        }
    }

    // Delete a card
    public void deleteCard(int cardId) {
        Card card = entityManager.find(Card.class, cardId);
        if (card != null) {
            entityManager.remove(card);
        }
    }
}
