package edu.usc.csci310.project.responses;

import java.util.List;
import java.util.Map;

//simple object that will contain the fact of whether a peerson is soulmate enemy and be sent to front end
//contains username, favorite songs list, and boolean flag for if both are each others soulmate/enemy
public class SoulmateEnemyResponse {
    private String user;
    private List<Map<String, Object>> favoriteSongs;
    private boolean isMutual;

    public SoulmateEnemyResponse(String user, List<Map<String, Object>> favoriteSongs, boolean isMutual) {
        this.user = user;
        this.favoriteSongs = favoriteSongs;
        this.isMutual = isMutual;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public List<Map<String, Object>> getFavoriteSongs() {
        return favoriteSongs;
    }

    public void setFavoriteSongs(List<Map<String, Object>> favoriteSongs) {
        this.favoriteSongs = favoriteSongs;
    }


    public boolean isMutual() {
        return isMutual;
    }

    public void setMutual(boolean mutual) {
        isMutual = mutual;
    }
}
