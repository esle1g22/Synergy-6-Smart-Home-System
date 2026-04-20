package app.model;

import java.time.LocalDateTime;

public class Suggestion {
    private int suggestionId;
    private int userId;
    private String message;
    private double potentialSaving;
    private boolean viewed;
    private LocalDateTime createdDateTime;

    public Suggestion(int suggestionId, int userId, String message, double potentialSaving, boolean viewed, LocalDateTime createdDateTime) {
        this.suggestionId = suggestionId;
        this.userId = userId;
        this.message = message;
        this.potentialSaving = potentialSaving;
        this.viewed = viewed;
        this.createdDateTime = createdDateTime;
    }

    public int getSuggestionId() {return suggestionId;}

    public String getMessage() {return message;}
}
