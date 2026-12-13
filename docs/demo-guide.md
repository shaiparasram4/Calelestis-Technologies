# Live demo and Q&A guide

## 5-minute introduction
Present the problem, the value of each international enterprise, UML, architecture, and advanced features. Explain the difference between simulated coordination and a production platform.

## 20-minute Swing demonstration
1. (3 min) Start normal Maven/Faker mode. Log in as admin. Show 4 enterprises, 8 organizations, 10 specialist accounts and configuration. Show report and audit. Create a temporary enterprise and organization, edit them and remove them in reverse order. Demonstrate invalid email or weak password when creating an account.
2. (3 min) Log in as enterprise1. Show it can manage only its own organization/accounts. Log out. Try incorrect login once to show generic error.
3. (3 min) Log in as soc_analyst. Report a new incident with impact 5 and likelihood 4. Note critical severity. Send TRIAGE to incident_manager. Log out.
4. (3 min) Log in as incident_manager. Open Work requests, select the new TRIAGE request and update OPEN -> ACCEPTED -> IN_PROGRESS -> COMPLETED with notes. Send THREAT_REVIEW from Incidents to threat_analyst. Explain this crosses enterprise and country.
5. (3 min) Log in as threat_analyst. Accept the request and send MALWARE_REVIEW to malware_analyst. Use seeded cases to demonstrate the remaining downstream paths. Show a seeded completed incident, compliance closure, and the request history. Explain the parallel cloud containment branch.
6. (3 min) Log in as admin. Show aggregate status bars, cross-organization and cross-enterprise metrics, CSV export, and audit history. Restart to show local persistence.
7. (2 min) Explain each team member's actual contributions and summarize how all enterprises provide value. Do not invent individual work. Reset demo data only if needed.

## Work-request routes
| Type | Sender | Recipient | Boundary |
|---|---|---|---|
| TRIAGE | SOC analyst | Incident manager | Same org |
| THREAT_REVIEW | Incident manager | Threat analyst | Cross enterprise |
| MALWARE_REVIEW | Threat analyst | Malware analyst | Same org |
| EVIDENCE_REVIEW | Malware analyst | Forensics | Cross org, same enterprise |
| RESPONSE_PLAN | Forensics | Response coordinator | Cross enterprise |
| SYSTEM_RECOVERY | Response coordinator | Recovery engineer | Cross enterprise |
| CLOUD_CONTAINMENT | Response coordinator | Cloud engineer | Cross enterprise |
| BACKUP_VALIDATION | Cloud engineer | Backup engineer | Cross org, same enterprise |
| COMPLIANCE_REVIEW | Recovery engineer | Compliance officer | Cross enterprise |

## Q&A prompts
- Why use ArrayList? Dynamic storage for domain objects; generic typing makes traversal type-safe.
- Where are Collection and Iterator? Service.report traverses work requests using an explicit Iterator; App and Seed use enhanced for loops.
- Why not put permissions only in buttons? Service checks scopes and role-specific actions even if UI restrictions are bypassed.
- How does password security work? Unique salt and PBKDF2-HMAC-SHA256 derived hash; no plaintext in model. Demo passwords are shared for convenience only.
- How does data persist? Local snapshot, restricted input filter, atomic file move if available.
- What makes the ecosystem valuable? Detection, specialized intelligence, coordinated response, recovery and compliance across independent enterprises; no single partner has all capabilities.
- Is risk scoring AI? No: deterministic impact × likelihood; AI assisted the design and implementation, and the algorithm remains explainable.
- How is Faker used? Seed creates synthetic people and company labels with seeded Java Faker; request routing and workflow states are controlled fixtures. Offline mode exists only for development checks.
- What would production require? Auth provider/MFA, encrypted storage and transport, concurrency, server API, authorization audit, privacy review, protected logs and real integrations.

## Actual contributions (complete before submission)
Record real names, files implemented or reviewed, tests personally executed, commits and demo sections. Everyone should understand the full system. Follow course rules on AI assistance and attribution.

## Rubric verification
| Requirement | Implementation / verification |
|---|---|
| 1 network, 4 enterprises, 8 organizations, 10 operational roles | Seed and Model; automated count checks |
| 8+ requests and cross-entity routes | 9 types, 27 seeded instances, cross-boundary assertions |
| Role work areas | Shared role-specific tabs, data scope and actions; admin/SOC smoke check |
| CRUD and admin CRUD | Service and App, tested creation/update/deletion and protected references |
| Validation and UUID | Service validation, Model.id |
| Status management | OPEN / ACCEPTED / IN_PROGRESS / COMPLETED or sender CANCELLED; checked |
| Faker | Maven dependency and actual provider calls; online execution pending |
| Reporting | Scoped counts, status bars, cross-boundary counts, CSV |
| Advanced | Password hashing, risk score, audit, snapshot persistence |
| Documentation | Proposal, slide PDF, component PDF, UML PDF |
| Remaining personal verification | Run normal mode, test every role and UI action, rehearse, record actual contributions, upload to Canvas/GitHub |
