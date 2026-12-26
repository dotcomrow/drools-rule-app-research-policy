package com.dotcomrow.rules.research;

/** Domain-neutral facts submitted by research collection and processing workers. */
public class ResearchPolicyRequest {
    private String requestId;
    private String decisionPoint;
    private String sourceType;
    private String artifactType;
    private String currentStatus;
    private int contentLength;
    private int depth;
    private int attempts;
    private int complaintCount;
    private int featureRequestCount;
    private int strengthCount;
    private int conceptCount;
    private int distinctSourceCount;
    private int ratingCount;
    private double confidence;
    private double engagementScore;
    private double rating;
    private double price;
    private double currentScore;
    private int currentPriority;
    private boolean aiAvailable;
    private boolean embeddingAvailable;

    public ResearchPolicyRequest() {}

    public String getRequestId() { return requestId; }
    public void setRequestId(String value) { this.requestId = value; }
    public String getDecisionPoint() { return decisionPoint; }
    public void setDecisionPoint(String value) { this.decisionPoint = value; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String value) { this.sourceType = value; }
    public String getArtifactType() { return artifactType; }
    public void setArtifactType(String value) { this.artifactType = value; }
    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String value) { this.currentStatus = value; }
    public int getContentLength() { return contentLength; }
    public void setContentLength(int value) { this.contentLength = value; }
    public int getDepth() { return depth; }
    public void setDepth(int value) { this.depth = value; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int value) { this.attempts = value; }
    public int getComplaintCount() { return complaintCount; }
    public void setComplaintCount(int value) { this.complaintCount = value; }
    public int getFeatureRequestCount() { return featureRequestCount; }
    public void setFeatureRequestCount(int value) { this.featureRequestCount = value; }
    public int getStrengthCount() { return strengthCount; }
    public void setStrengthCount(int value) { this.strengthCount = value; }
    public int getConceptCount() { return conceptCount; }
    public void setConceptCount(int value) { this.conceptCount = value; }
    public int getDistinctSourceCount() { return distinctSourceCount; }
    public void setDistinctSourceCount(int value) { this.distinctSourceCount = value; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int value) { this.ratingCount = value; }
    public double getConfidence() { return confidence; }
    public void setConfidence(double value) { this.confidence = value; }
    public double getEngagementScore() { return engagementScore; }
    public void setEngagementScore(double value) { this.engagementScore = value; }
    public double getRating() { return rating; }
    public void setRating(double value) { this.rating = value; }
    public double getPrice() { return price; }
    public void setPrice(double value) { this.price = value; }
    public double getCurrentScore() { return currentScore; }
    public void setCurrentScore(double value) { this.currentScore = value; }
    public int getCurrentPriority() { return currentPriority; }
    public void setCurrentPriority(int value) { this.currentPriority = value; }
    public boolean isAiAvailable() { return aiAvailable; }
    public void setAiAvailable(boolean value) { this.aiAvailable = value; }
    public boolean isEmbeddingAvailable() { return embeddingAvailable; }
    public void setEmbeddingAvailable(boolean value) { this.embeddingAvailable = value; }
    public boolean hasDecisionPoint() { return decisionPoint != null && !decisionPoint.trim().isEmpty(); }
}
