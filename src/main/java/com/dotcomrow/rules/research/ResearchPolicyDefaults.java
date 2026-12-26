package com.dotcomrow.rules.research;

public final class ResearchPolicyDefaults {
    private ResearchPolicyDefaults() {}

    public static ResearchPolicyDecision create(ResearchPolicyRequest request) {
        ResearchPolicyDecision decision = new ResearchPolicyDecision();
        decision.setRequestId(request.getRequestId());
        decision.setDecisionPoint(request.getDecisionPoint());
        decision.setOutcome("PROCESS");
        decision.setUseAiSummary(request.isAiAvailable());
        decision.setCreateEmbedding(request.isEmbeddingAvailable());
        decision.setEmitObservations(true);
        decision.setFollowLinks(true);
        decision.setPromoteInvestigation(false);
        decision.setMaxConcepts(15);
        decision.setMaxSummaryCharacters(700);
        decision.setPriority(request.getCurrentPriority() > 0 ? request.getCurrentPriority() : 100);
        decision.setRevisitHours(168);
        decision.setOpportunityScore(Math.max(0.0, Math.min(100.0, request.getCurrentScore())));
        decision.setMinimumConfidence(0.55);
        decision.setRuleVersion("research-policy-1.0");
        decision.addReason("default-policy");
        return decision;
    }

    public static ResearchPolicyDecision invalid(String reason) {
        ResearchPolicyDecision decision = new ResearchPolicyDecision();
        decision.setOutcome("REVIEW");
        decision.setUseAiSummary(false);
        decision.setCreateEmbedding(false);
        decision.setEmitObservations(false);
        decision.setFollowLinks(false);
        decision.setMaxConcepts(0);
        decision.setMaxSummaryCharacters(700);
        decision.setPriority(0);
        decision.setRevisitHours(168);
        decision.setMinimumConfidence(1.0);
        decision.setRuleVersion("research-policy-1.0");
        decision.addReason(reason);
        return decision;
    }
}
