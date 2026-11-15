package com.dotcomrow.rules.research;

import static org.junit.Assert.*;

import java.util.Collection;
import org.junit.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class ResearchPolicyRulesTest {
    private ResearchPolicyDecision evaluate(ResearchPolicyRequest request) {
        KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
        KieSession session = container.newKieSession("research-policy-ksession");
        try {
            session.insert(request);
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
        ResearchPolicyDecision decision = evaluate(request);
        assertEquals("PROMOTE", decision.getOutcome());
        assertTrue(decision.isPromoteInvestigation());
        assertTrue(decision.isUseAiSummary());
        assertTrue(decision.getOpportunityScore() >= 60.0);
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
