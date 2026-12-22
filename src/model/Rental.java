package model;

import java.util.Objects;

public class Rental {

    private final Long id;
    private final Long customerId;
    private final Long gameId;

    private boolean returned;

    public Rental(Long id, Long customerId, Long gameId) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (customerId == null) {
            throw new IllegalArgumentException("customerId must not be null");
        }
        if (gameId == null) {
            throw new IllegalArgumentException("gameId must not be null");
        }
        this.id = id;
        this.customerId = customerId;
        this.gameId = gameId;
        this.returned = false;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getGameId() {
        return gameId;
    }

    public synchronized boolean isReturned() {
        return returned;
    }

    public synchronized boolean markAsReturned() {
        if (returned) {
            return false;
        }
        returned = true;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Rental other)) {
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
        return "Rental{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", gameId=" + gameId +
                ", returned=" + isReturned() +
                '}';
    }
}