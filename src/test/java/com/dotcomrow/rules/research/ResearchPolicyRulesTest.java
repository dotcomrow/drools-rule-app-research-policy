package com.dotcomrow.rules.research;

import static org.junit.Assert.*;

import java.util.Collection;
import org.junit.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class ResearchPolicyRulesTest {
    private ResearchPolicyDecision evaluate(ResearchPolicyRequest request, ProjectPolicyRule... rules) {
        KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
        KieSession session = container.newKieSession("research-policy-ksession");
        try {
            session.insert(request);
            for (ProjectPolicyRule rule : rules) session.insert(rule);
            session.fireAllRules();
            Collection<?> objects = session.getObjects(value -> value instanceof ResearchPolicyDecision);
            assertEquals(1, objects.size());
            return (ResearchPolicyDecision) objects.iterator().next();
        } finally {
            session.dispose();
        }
    }

    @Test
    public void promotesRecurringPainAndFeatureDemand() {
        ResearchPolicyRequest request = new ResearchPolicyRequest();
        request.setDecisionPoint("artifact-processing");
        request.setSourceType("apple-app-store");
        request.setComplaintCount(3);
        request.setFeatureRequestCount(2);
        request.setConceptCount(8);
        request.setAiAvailable(true);
        request.setEmbeddingAvailable(true);
        ProjectPolicyRule complaints = new ProjectPolicyRule();
        complaints.setRuleKey("recurring-complaints");
        complaints.setVersion(1);
        complaints.setDecisionPoint("artifact-processing");
        complaints.setMinimumComplaints(2);
        complaints.setComplaintWeight(12.0);
        complaints.setMaximumScoreContribution(60.0);
        complaints.setReason("recurring-complaints");
        ProjectPolicyRule features = new ProjectPolicyRule();
        features.setRuleKey("feature-request-convergence");
        features.setVersion(1);
        features.setDecisionPoint("artifact-processing");
        features.setMinimumFeatureRequests(2);
        features.setFeatureRequestWeight(15.0);
        features.setMaximumScoreContribution(60.0);
        features.setUseAiSummary(true);
        features.setReason("feature-request-convergence");
        ResearchPolicyDecision decision = evaluate(request, complaints, features);
        assertEquals("PROMOTE", decision.getOutcome());
        assertTrue(decision.isPromoteInvestigation());
        assertTrue(decision.isUseAiSummary());
        assertTrue(decision.getOpportunityScore() >= 60.0);
    }

    @Test
    public void ignoresConfiguredRulesWhoseConditionsDoNotMatch() {
        ResearchPolicyRequest request = new ResearchPolicyRequest();
        request.setDecisionPoint("artifact-processing");
        request.setComplaintCount(1);
        ProjectPolicyRule rule = new ProjectPolicyRule();
        rule.setRuleKey("recurring-complaints");
        rule.setVersion(2);
        rule.setDecisionPoint("artifact-processing");
        rule.setMinimumComplaints(2);
        rule.setComplaintWeight(50.0);
        rule.setReason("recurring-complaints");
        ResearchPolicyDecision decision = evaluate(request, rule);
        assertEquals(0.0, decision.getOpportunityScore(), 0.001);
        assertFalse(decision.getReasons().contains("recurring-complaints"));
    }

    @Test
    public void keepsLowSignalEvidenceButAvoidsExpensiveProcessing() {
        ResearchPolicyRequest request = new ResearchPolicyRequest();
        request.setDecisionPoint("artifact-processing");
        request.setConceptCount(2);
        request.setAiAvailable(true);
        request.setEmbeddingAvailable(true);
        ResearchPolicyDecision decision = evaluate(request);
        assertEquals("PROCESS", decision.getOutcome());
        assertFalse(decision.isUseAiSummary());
        assertFalse(decision.isCreateEmbedding());
        assertEquals(8, decision.getMaxConcepts());
    }

    @Test
    public void stopsLinkExpansionAfterDefaultDepth() {
        ResearchPolicyRequest request = new ResearchPolicyRequest();
        request.setDecisionPoint("discovery-frontier");
        request.setDepth(3);
        ResearchPolicyDecision decision = evaluate(request);
        assertFalse(decision.isFollowLinks());
        assertTrue(decision.getReasons().contains("maximum-default-depth"));
    }

    @Test
    public void sendsRepeatedFetchFailuresForReview() {
        ResearchPolicyRequest request = new ResearchPolicyRequest();
        request.setDecisionPoint("discovery-frontier");
        request.setAttempts(5);
        ResearchPolicyDecision decision = evaluate(request);
        assertEquals("REVIEW", decision.getOutcome());
        assertEquals(25, decision.getPriority());
    }
}
