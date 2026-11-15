# drools-rule-app-research-policy

Generic Drools/KIE policy decisions for the Suncoast research platform. The
rules tune processing cost, observation emission, concept limits, opportunity
priority, investigation promotion, crawl expansion, retry escalation, and
revisit timing. Research workers remain responsible for every side effect.

## Facts

- `com.dotcomrow.rules.research.ResearchPolicyRequest`
- `com.dotcomrow.rules.research.ResearchPolicyDecision`

Decision points currently used by the platform are `artifact-processing` and
`discovery-frontier`. The contract is domain-neutral so future news, trading,
market, customer-voice, and competitor-intelligence policies can use it.

## Build and test

```sh
JAVA_HOME=/opt/homebrew/opt/openjdk@11/libexec/openjdk.jdk/Contents/Home mvn -q clean test package
```

## Deployment

1. Create `dotcomrow/drools-rule-app-research-policy` with default branch `prod`.
2. Add the GitHub topic `drools-rules-app`.
3. Push this repository so its workflow publishes the KJAR.
4. The `rules-apps` ApplicationSet discovers and registers the container.
5. Verify `research-policy` is `STARTED`, then set `RESEARCH_RULES_ENABLED=true`
   in the research collection and processing service ConfigMaps.

Registration and Workbench import are performed through their APIs. This rule
app intentionally does not restart the shared Workbench or KIE Server workloads;
automatic per-rule-app restarts can interrupt unrelated rule containers and can
turn an external credential problem into a platform-wide outage.

Container: `research-policy`

Session: `research-policy-ksession`
Internal endpoint:
`http://kie-server-auth-proxy.drools.svc.cluster.local:8080/kie-server/services/rest/server/containers/instances/research-policy`

If KIE is unavailable or returns an invalid result, the research services use
their deterministic built-in policy and record that fallback in decision audit
metadata. Drools never fetches URLs, calls AI, writes records, or starts work.
