package com.example.rebuild.ejbClient;


import com.example.rebuild.ejb.CardDTO;
import jakarta.ejb.Remote;
import java.util.List;

@Remote
public interface CardServiceRemote {

    void insertCard(String title, String content, int userId);

    List<CardDTO> getCardsByUser(int userId);

    CardDTO getCardById(int cardId);

    void updateCard(int cardId, String title, String content);

    void deleteCard(int cardId);
}

