package com.dotcomrow.rules.research;

import java.util.ArrayList;
import java.util.List;

/** Decision/action plan returned to the worker that owns the side effects. */
public class ResearchPolicyDecision {
    private String requestId;
    private String decisionPoint;
    private String outcome;
    private boolean useAiSummary;
    private boolean createEmbedding;
    private boolean emitObservations;
    private boolean followLinks;
    private boolean promoteInvestigation;
    private int maxConcepts;
    private int maxSummaryCharacters;
    private int priority;
    private int revisitHours;
    private double opportunityScore;
    private double minimumConfidence;
    private String ruleVersion;
    private List<String> reasons = new ArrayList<>();

    public ResearchPolicyDecision() {}
    public String getRequestId() { return requestId; }
    public void setRequestId(String value) { this.requestId = value; }
    public String getDecisionPoint() { return decisionPoint; }
    public void setDecisionPoint(String value) { this.decisionPoint = value; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String value) { this.outcome = value; }
    public boolean isUseAiSummary() { return useAiSummary; }
    public void setUseAiSummary(boolean value) { this.useAiSummary = value; }
    public boolean isCreateEmbedding() { return createEmbedding; }
    public void setCreateEmbedding(boolean value) { this.createEmbedding = value; }
    public boolean isEmitObservations() { return emitObservations; }
    public void setEmitObservations(boolean value) { this.emitObservations = value; }
    public boolean isFollowLinks() { return followLinks; }
    public void setFollowLinks(boolean value) { this.followLinks = value; }
    public boolean isPromoteInvestigation() { return promoteInvestigation; }
    public void setPromoteInvestigation(boolean value) { this.promoteInvestigation = value; }
    public int getMaxConcepts() { return maxConcepts; }
    public void setMaxConcepts(int value) { this.maxConcepts = value; }
    public int getMaxSummaryCharacters() { return maxSummaryCharacters; }
    public void setMaxSummaryCharacters(int value) { this.maxSummaryCharacters = value; }
    public int getPriority() { return priority; }
    public void setPriority(int value) { this.priority = value; }
    public int getRevisitHours() { return revisitHours; }
    public void setRevisitHours(int value) { this.revisitHours = value; }
    public double getOpportunityScore() { return opportunityScore; }
    public void setOpportunityScore(double value) { this.opportunityScore = value; }
    public double getMinimumConfidence() { return minimumConfidence; }
    public void setMinimumConfidence(double value) { this.minimumConfidence = value; }
    public String getRuleVersion() { return ruleVersion; }
    public void setRuleVersion(String value) { this.ruleVersion = value; }
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> value) { this.reasons = value == null ? new ArrayList<>() : value; }
    public void addReason(String value) { if (!hasReason(value)) reasons.add(value); }
    public boolean hasReason(String value) { return reasons != null && reasons.contains(value); }
}
