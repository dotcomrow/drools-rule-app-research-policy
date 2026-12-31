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

Run `bash scripts/test-workbench-token.sh` with Bash and jq to exercise the
Workbench importer's token handling offline. The importer retries temporary
network errors and HTTP 408, 429 and 5xx responses for up to five minutes per
container start. Other HTTP errors and invalid token responses fail the attempt
immediately. The whole Job retains its 15-minute deadline.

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

## Source-of-truth policy

Git is the only authoring source for executable DRL/DMN/package content.
Business Central is an operational inspection surface, not an editor. Changes
made in Workbench are unsupported and are discarded when the import job resets
the local Workbench repository to the configured Git branch.

Project-owned tuning, version history, and decision audit are durable application
data in the research Oracle PostgreSQL database. Workers load that configuration,
send it to this stateless KJAR as facts, and persist the returned decision. This
package must not create durable KIE sessions, processes, tasks, or audit records.

Container: `research-policy`

Session: `research-policy-ksession`
Internal endpoint:
`http://kie-server-auth-proxy.drools.svc.cluster.local:8080/kie-server/services/rest/server/containers/instances/research-policy`

If KIE is unavailable or returns an invalid result, the research services use
their deterministic built-in policy and record that fallback in decision audit
metadata. Drools never fetches URLs, calls AI, writes records, or starts work.

## License

Original work in this repository is licensed under the
[GNU Affero General Public License, version 3 only](LICENSE) (`AGPL-3.0-only`).
Third-party materials and files with separate license notices retain their own terms.
