package model;

import java.util.List;
import java.util.Objects;

public class Game {

    private final Long id;
    private final String title;
    private final List<String> platforms;
    private int availableCopies;

    public Game(Long id, String title, List<String> platforms, int availableCopies) {
    	
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (platforms == null || platforms.isEmpty()) {
            throw new IllegalArgumentException("platforms must not be null or empty");
        }
        for (String p : platforms) {
            if (p == null || p.isBlank()) {
                throw new IllegalArgumentException("platform must not be null or blank");
            }
        }
        if (availableCopies < 0) {
            throw new IllegalArgumentException("availableCopies must not be negative");
        }
        
        this.id = id;
        this.title = title;
        this.platforms = List.copyOf(platforms);
        this.availableCopies = availableCopies;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getPlatforms() {
        return platforms;
    }

    public synchronized int getAvailableCopies() {
        return availableCopies;
    }
    
    public synchronized boolean tryBorrow() {
        if (availableCopies <= 0) {
            return false;
        }
        availableCopies--;
        return true;
    }
    
    public synchronized void returnCopy() {
        availableCopies++;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Game other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Game{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", platforms=" + platforms +
                ", availableCopies=" + availableCopies +
                '}';
    }
}