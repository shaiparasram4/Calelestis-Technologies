# Calelestis Technologies
## Global Security Operations | INFO 5100 Final Project
**Student / project owner:** Shai Rashada-Parasram  
**Course:** Northeastern University INFO 5100  
**Edition:** Commented study version (AI-assisted).

Every Java source file contains explanatory comments above meaningful declarations, statements and control-flow blocks. Whitespace and comments were updated without changing executable code. Start with `Model.java`, `Service.java` (particularly `report`), and `App.java` to prepare for the Q&A.

Academic prototype for cross-border cybersecurity incident coordination. All records are synthetic. The company name is used as requested; the example partner enterprises are fictional.

### Run in NetBeans (JDK 17 or newer)
1. Extract the ZIP. Open NetBeans > File > Open Project and select the folder containing `pom.xml`.
2. Ensure JDK 17+ is selected. An internet connection is needed the first time Maven downloads Java Faker and plugins.
3. Right-click the project > Clean and Build. Then Run (choose `com.calelestis.App` if prompted). Alternatively from a terminal with Maven: `mvn clean compile exec:java`.
4. Sign in as `admin` with `Calelestis!2026`. The normal startup generates synthetic records with Java Faker 1.0.2. The Configuration tab can regenerate the dataset (destructive; confirmation required).
5. For automated checks using real Faker: `mvn compile exec:java -Dexec.mainClass=com.calelestis.SelfTest`.

### Offline development mode
If Maven downloads are blocked, JDK alone is sufficient to compile and test the code, using deterministic fixtures (not Faker). On Windows PowerShell from project folder:
```powershell
New-Item -ItemType Directory -Force build/classes | Out-Null
$files = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -d build/classes $files
java -cp build/classes com.calelestis.SelfTest --offline
java -cp build/classes com.calelestis.App --offline
```
Offline and normal datasets are separate. Use normal Maven/Faker mode for the graded demo. Faker dependency is declared in pom.xml and its real name/company providers are invoked in Seed.java; its execution was not verified in the isolated build environment because Maven Central was unreachable. The offline mode is not a replacement for the required Faker demo.

### Demo accounts
All demo-only accounts initially use `Calelestis!2026`. Change passwords for any non-demo deployment. No real security incident records should be entered.

| Username | Role | Enterprise / organization |
|---|---|---|
| admin | System administrator | Global |
| enterprise1 | Enterprise administrator | Corporate Cybersecurity |
| enterprise2 | Enterprise administrator | Threat Intelligence |
| enterprise3 | Enterprise administrator | Incident Response |
| enterprise4 | Enterprise administrator | Cloud Infrastructure |
| soc_analyst | SOC analyst | Corporate / Security Operations |
| incident_manager | Incident manager | Corporate / Security Operations |
| recovery_engineer | IT recovery engineer | Corporate / IT Recovery |
| threat_analyst | Threat intelligence analyst | Threat Intelligence / Threat Research |
| malware_analyst | Malware analyst | Threat Intelligence / Threat Research |
| forensics | Digital forensics investigator | Threat Intelligence / Digital Forensics |
| response_coordinator | Incident response coordinator | Incident Response / Response Coordination |
| compliance | Compliance officer | Incident Response / Compliance |
| cloud_engineer | Cloud security engineer | Cloud Infrastructure / Cloud Security |
| backup_engineer | Backup engineer | Cloud Infrastructure / Backup Operations |

### Architecture
- `Model.java`: network, enterprises, organizations, accounts, incidents, requests and enumerations.
- `Service.java`: scoped access, validation, CRUD, request routing, status transitions, reports using Collection and Iterator.
- `Security.java`: salted PBKDF2-HMAC-SHA256 (600,000 iterations), password policy and constant-time hash comparison; Service limits failed attempts in memory.
- `Seed.java`: Java Faker synthetic people and company names, predefined workflows; optional offline fixture.
- `Store.java`: local serialized snapshot with allow-list filter and atomic replacement when available.
- `App.java`: Swing role-scoped tabs, admin directories, dialogs, search, sort, summary bars, CSV and audit log.
- `SelfTest.java`: executable integration checks.

### Scope and limitations
One network, four enterprises, eight organizations, ten specialist roles plus five admins; 15 incidents and 27 work requests at initial seed. Nine workflow request types. Role workspaces reuse common Swing components with scoped data and actions. Enterprises, organizations, accounts and incidents support CRUD (referential integrity prevents destructive deletion of linked records); requests can be created, read, updated and cancelled rather than physically deleted to preserve audit history. System admins manage enterprises; enterprise admins manage their own organizations and specialist accounts. No separate network or organization admin roles are needed for the stated count. Risk scoring is a transparent impact × likelihood rule, not AI. Local single-user desktop simulator, not a live multi-user security platform, not production security, no external network integrations. Demo credentials are public, lockout is session-local, audit log is not tamper-proof, and local snapshots are not encrypted. Do not import untrusted serialized data. No database required. The UI uses eight-character ID prefixes; detail views show full UUIDs for incident and request records.

### Presentation and submission
See `docs/` for proposal, presentation, component diagram, UML diagram, demo walkthrough, test output and rubric checklist. Submit required PDFs separately to Canvas, not the ZIP. Push the extracted project folder including docs to GitHub. Verify real Faker startup on your own computer before submission. Add actual teammate names and contributions; do not claim work you did not perform. The supplied presentation has a contribution discussion placeholder rather than invented assignments.
