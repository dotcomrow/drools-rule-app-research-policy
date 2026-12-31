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

## Workbench import

Argo CD manages one named import Job. Keep the completed Job until a sync
replaces it. A completion TTL deletes desired state and triggers an unnecessary
self-heal import. The publish workflow stamps the Job with the release version
so a new release still triggers a fresh import.

Temporary connection failures and HTTP 408, 429 and 5xx responses back off
from five seconds to one minute for up to two hours. The Job deadline is
135 minutes including scheduling, setup and import. A terminal token error
or exhausted token budget exits with code 42 and fails the Job without
replaying credentials. Other failures retain the Kubernetes retry budget.

Run `bash scripts/test-workbench-token.sh` with kubectl, yq v4 and jq to check
the rendered Job and exercise token recovery offline.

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
