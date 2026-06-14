package com.example.rebuild.standaloneClient;

import com.example.rebuild.ejb.CardDTO;
import com.example.rebuild.ejb.CardService;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;

@Named("cardBean")
@ViewScoped // <-- was @RequestScoped
public class CardBean implements Serializable {

    // Add-card fields
    private String title;
    private String content;
    private Part image;

    // Edit state
    private Integer selectedCardId;
    private String editTitle;
    private String editContent;
    private boolean editing;

    @EJB
    private CardService cardService;

    @EJB
    private com.example.rebuild.ejb.S3StorageService s3StorageService;

    // --- Add ---
    public void addCard() {
        Integer userId = (Integer) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("userId");
        if (userId == null)
            return;

        try {
            String imageUrl = uploadImageIfPresent(userId);
            cardService.insertCard(title, content, userId, imageUrl);
            clearAddFields();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Card added.", null));
        } catch (IllegalArgumentException | IllegalStateException | IOException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    // --- List (for current user) ---
    public List<CardDTO> getUserCards(int ignored) { // keep signature your page uses
        Integer userId = (Integer) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("userId");
        return userId == null ? List.of() : cardService.getCardsByUser(userId);
    }

    // --- Begin edit ---
    public void beginEdit(CardDTO card) {
        this.selectedCardId = card.getId();
        this.editTitle = card.getTitle();
        this.editContent = card.getContent();
        this.editing = true;
    }

    // --- Save edit ---
    public void saveEdit() {
        if (selectedCardId == null)
            return;

        // (Optional) ownership check before update
        Integer userId = (Integer) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("userId");
        CardDTO existing = cardService.getCardById(selectedCardId);
        if (existing == null || (userId != null && existing.getUserId() != userId)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Not allowed.", null));
            cancelEdit();
            return;
        }

        cardService.updateCard(selectedCardId, editTitle, editContent);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Card updated.", null));
        cancelEdit(); // reset state
    }

    // --- Cancel edit ---
    public void cancelEdit() {
        this.selectedCardId = null;
        this.editTitle = null;
        this.editContent = null;
        this.editing = false;
    }

    // --- Delete ---
    public void deleteCard(int cardId) {
        // (Optional) ownership check before delete
        Integer userId = (Integer) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("userId");
        CardDTO existing = cardService.getCardById(cardId);
        if (existing == null || (userId != null && existing.getUserId() != userId)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Not allowed.", null));
            return;
        }

        cardService.deleteCard(cardId);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Card deleted.", null));

        // if we deleted the one being edited, reset edit state
        if (Integer.valueOf(cardId).equals(selectedCardId))
            cancelEdit();
    }

    private void clearAddFields() {
        title = "";
        content = "";
    }

    private String uploadImageIfPresent(int userId) throws IOException {
        if (image == null || image.getSize() == 0) {
            return null;
        }
        try (var inputStream = image.getInputStream()) {
            return s3StorageService.uploadCardImage(
                    inputStream,
                    image.getSize(),
                    image.getContentType(),
                    image.getSubmittedFileName(),
                    userId);
        }
    }

    // Getters & setters for JSF bindings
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

    public Part getImage() {
        return image;
    }

    public void setImage(Part image) {
        this.image = image;
    }

    public Integer getSelectedCardId() {
        return selectedCardId;
    }

    public boolean isEditing() {
        return editing;
    }

    public String getEditTitle() {
        return editTitle;
    }

    public void setEditTitle(String editTitle) {
        this.editTitle = editTitle;
    }

    public String getEditContent() {
        return editContent;
    }

    public void setEditContent(String editContent) {
        this.editContent = editContent;
    }
}
