package edu.usc.csci310.project.requests;

public class PrivacyUpdateRequest {
    private boolean favorites_is_private;

    // Getters and Setters
    public boolean isFavorites_is_private() {
        return favorites_is_private;
    }

    public void setFavorites_is_private(boolean favorites_is_private) {
        this.favorites_is_private = favorites_is_private;
    }
}