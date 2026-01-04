package edu.usc.csci310.project.requests;

public class SongReorderRequest {
    private int songId1;
    private int position1;
    private int songId2;
    private int position2;

    // Getters and Setters
    public int getSongId1() {
        return songId1;
    }

    public void setSongId1(int songId1) {
        this.songId1 = songId1;
    }

    public int getPosition1() {
        return position1;
    }

    public void setPosition1(int position1) {
        this.position1 = position1;
    }

    public int getSongId2() {
        return songId2;
    }

    public void setSongId2(int songId2) {
        this.songId2 = songId2;
    }

    public int getPosition2() {
        return position2;
    }

    public void setPosition2(int position2) {
        this.position2 = position2;
    }
}