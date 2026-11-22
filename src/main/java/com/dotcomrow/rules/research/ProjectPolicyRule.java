package com.dotcomrow.rules.research;

import java.util.ArrayList;
import java.util.List;

/** A versioned, project-owned rule fact evaluated by the generic Drools policy. */
public class ProjectPolicyRule {
    private String ruleKey;
    private int version;
    private String decisionPoint;
    private int minimumComplaints;
    private int minimumFeatureRequests;
    private int minimumStrengths;
    private int minimumDistinctSources;
    private int minimumRatingCount;
    private Double maximumRating;
    private double minimumEngagementScore;
    private List<String> sourceTypes = new ArrayList<>();
    private double baseScore;
    private double complaintWeight;
    private double featureRequestWeight;
    private double sourceWeight;
    private double strengthWeight;
    private double maximumScoreContribution = 100.0;
    private int priority = 100;
    private int revisitHours = 168;
    private Double minimumConfidence;
    private Boolean useAiSummary;
    private boolean promoteImmediately;
    private String reason;

    public ProjectPolicyRule() {}

    public boolean matches(ResearchPolicyRequest request) {
        return request != null
            && decisionPoint != null && decisionPoint.equals(request.getDecisionPoint())
            && request.getComplaintCount() >= minimumComplaints
            && request.getFeatureRequestCount() >= minimumFeatureRequests
            && request.getStrengthCount() >= minimumStrengths
            && request.getDistinctSourceCount() >= minimumDistinctSources
            && request.getRatingCount() >= minimumRatingCount
            && (maximumRating == null || request.getRating() <= maximumRating)
            && request.getEngagementScore() >= minimumEngagementScore
            && (sourceTypes == null || sourceTypes.isEmpty() || sourceTypes.contains(request.getSourceType()));
    }

    public double scoreContribution(ResearchPolicyRequest request) {
        double value = baseScore
            + request.getComplaintCount() * complaintWeight
            + request.getFeatureRequestCount() * featureRequestWeight
            + request.getDistinctSourceCount() * sourceWeight
            + request.getStrengthCount() * strengthWeight;
        return Math.max(0.0, Math.min(maximumScoreContribution, value));
    }

    public String getRuleKey() { return ruleKey; }
    public void setRuleKey(String value) { this.ruleKey = value; }
    public int getVersion() { return version; }
    public void setVersion(int value) { this.version = value; }
    public String getDecisionPoint() { return decisionPoint; }
    public void setDecisionPoint(String value) { this.decisionPoint = value; }
    public int getMinimumComplaints() { return minimumComplaints; }
    public void setMinimumComplaints(int value) { this.minimumComplaints = value; }
    public int getMinimumFeatureRequests() { return minimumFeatureRequests; }
    public void setMinimumFeatureRequests(int value) { this.minimumFeatureRequests = value; }
    public int getMinimumStrengths() { return minimumStrengths; }
    public void setMinimumStrengths(int value) { this.minimumStrengths = value; }
    public int getMinimumDistinctSources() { return minimumDistinctSources; }
    public void setMinimumDistinctSources(int value) { this.minimumDistinctSources = value; }
    public int getMinimumRatingCount() { return minimumRatingCount; }
    public void setMinimumRatingCount(int value) { this.minimumRatingCount = value; }
    public Double getMaximumRating() { return maximumRating; }
    public void setMaximumRating(Double value) { this.maximumRating = value; }
    public double getMinimumEngagementScore() { return minimumEngagementScore; }
    public void setMinimumEngagementScore(double value) { this.minimumEngagementScore = value; }
    public List<String> getSourceTypes() { return sourceTypes; }
    public void setSourceTypes(List<String> value) { this.sourceTypes = value == null ? new ArrayList<>() : value; }
    public double getBaseScore() { return baseScore; }
    public void setBaseScore(double value) { this.baseScore = value; }
    public double getComplaintWeight() { return complaintWeight; }
    public void setComplaintWeight(double value) { this.complaintWeight = value; }
    public double getFeatureRequestWeight() { return featureRequestWeight; }
    public void setFeatureRequestWeight(double value) { this.featureRequestWeight = value; }
    public double getSourceWeight() { return sourceWeight; }
    public void setSourceWeight(double value) { this.sourceWeight = value; }
    public double getStrengthWeight() { return strengthWeight; }
    public void setStrengthWeight(double value) { this.strengthWeight = value; }
    public double getMaximumScoreContribution() { return maximumScoreContribution; }
    public void setMaximumScoreContribution(double value) { this.maximumScoreContribution = value; }
    public int getPriority() { return priority; }
    public void setPriority(int value) { this.priority = value; }
    public int getRevisitHours() { return revisitHours; }
    public void setRevisitHours(int value) { this.revisitHours = value; }
    public Double getMinimumConfidence() { return minimumConfidence; }
    public void setMinimumConfidence(Double value) { this.minimumConfidence = value; }
    public Boolean getUseAiSummary() { return useAiSummary; }
    public void setUseAiSummary(Boolean value) { this.useAiSummary = value; }
    public boolean isPromoteImmediately() { return promoteImmediately; }
    public void setPromoteImmediately(boolean value) { this.promoteImmediately = value; }
    public String getReason() { return reason == null || reason.isBlank() ? ruleKey : reason; }
    public void setReason(String value) { this.reason = value; }
}
