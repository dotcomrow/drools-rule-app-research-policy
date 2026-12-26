package com.dotcomrow.rules.research;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.Test;
import org.kie.api.KieServices;
import org.kie.api.command.Command;
import org.kie.api.command.KieCommands;
import org.kie.api.runtime.ClassObjectFilter;
import org.kie.api.runtime.ExecutionResults;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.StatelessKieSession;

public class ResearchPolicyRulesTest {
    private ResearchPolicyDecision evaluate(ResearchPolicyRequest request, ProjectPolicyRule... rules) {
        KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
        StatelessKieSession session = container.newStatelessKieSession("research-policy-ksession");
        try {
            return evaluate(session, request, rules);
        } finally {
            container.dispose();
        }
    }

    private ResearchPolicyDecision evaluate(
        StatelessKieSession session, ResearchPolicyRequest request, ProjectPolicyRule... rules
    ) {
        KieCommands commands = KieServices.Factory.get().getCommands();
        List<Command<?>> batch = new ArrayList<>();
        batch.add(commands.newInsert(request, "request"));
        for (ProjectPolicyRule rule : rules) batch.add(commands.newInsert(rule));
        batch.add(commands.newFireAllRules());
        batch.add(commands.newGetObjects(new ClassObjectFilter(ResearchPolicyDecision.class), "decisions"));

        ExecutionResults result = session.execute(commands.newBatchExecution(batch));
        Collection<?> decisions = (Collection<?>) result.getValue("decisions");
        assertEquals(1, decisions.size());
        return (ResearchPolicyDecision) decisions.iterator().next();
    }

    @Test
    public void isolatesBatchesOnTheSameNamedSession() {
        KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
        StatelessKieSession session = container.newStatelessKieSession("research-policy-ksession");
        try {
            ResearchPolicyRequest discovery = new ResearchPolicyRequest();
            discovery.setRequestId("discovery-1");
            discovery.setDecisionPoint("discovery-frontier");
            discovery.setAttempts(5);
            ResearchPolicyDecision review = evaluate(session, discovery);
            assertEquals("REVIEW", review.getOutcome());
            assertEquals("discovery-1", review.getRequestId());

            ResearchPolicyRequest artifact = new ResearchPolicyRequest();
            artifact.setDecisionPoint("artifact-processing");
            for (String id : List.of("artifact-1", "artifact-2")) {
                artifact.setRequestId(id);
                ResearchPolicyDecision decision = evaluate(session, artifact);
                assertEquals(id, decision.getRequestId());
                assertEquals("artifact-processing", decision.getDecisionPoint());
                assertEquals("PROCESS", decision.getOutcome());
                assertEquals(8, decision.getMaxConcepts());
            }
        } finally {
            container.dispose();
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
