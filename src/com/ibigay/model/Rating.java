package com.ibigay.model;

public class Rating {
    private String ratingId;
    private String requestId;
    private String raterId;
    private String rateeId;
    private int score;
    private String comment;
    private String createdAt;

    public Rating() {
    }

    public Rating(String ratingId, String requestId, String raterId, String rateeId,
                  int score, String comment, String createdAt) {
        this.ratingId = ratingId;
        this.requestId = requestId;
        this.raterId = raterId;
        this.rateeId = rateeId;
        this.score = score;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getRatingId() { return ratingId; }
    public void setRatingId(String ratingId) { this.ratingId = ratingId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getRaterId() { return raterId; }
    public void setRaterId(String raterId) { this.raterId = raterId; }

    public String getRateeId() { return rateeId; }
    public void setRateeId(String rateeId) { this.rateeId = rateeId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}