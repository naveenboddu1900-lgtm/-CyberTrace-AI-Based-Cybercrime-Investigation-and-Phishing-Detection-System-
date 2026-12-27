# CyberTrace — Complete AI-Assisted Cybercrime Investigation System

A Java 17 / Spring Boot web application that combines authentication, security scanning, threat-intelligence lookups, investigation workflows, evidence integrity, incident tracking, AI-assisted analysis, and PDF reporting.

## Included modules (2–9)

| Module | Included functionality |
|---|---|
| 2. Database | Spring Data JPA repositories; H2 file database by default; optional MySQL profile; persistent users, scans, incidents, evidence, chain-of-custody events, and audit logs. |
| 3. Authentication | Registration, login, BCrypt password hashing, role-based authorization, seeded administrator account. |
| 4. Dashboard | Scan/incident/evidence counters, risk overview, scan history and administrator statistics. |
| 5. Threat intelligence | URL scanning; automatic IP/domain/hash detection; VirusTotal API v3 lookups; IP geolocation/network enrichment; DNS A/AAAA/MX/NS and RDAP domain information. |
| 6. Email analysis | Phishing/suspicious email heuristic analysis with optional LLM-assisted explanation. |
| 7. Digital evidence | Evidence upload, SHA-256 hashing, integrity verification, and persisted chain-of-custody event history. |
| 8. Investigation assistant | Investigation guidance and optional LLM-backed question answering with a rule-based fallback. |
| 9. Incident and reporting | Incident creation/status tracking, CSV export, scan PDF reports, audit log and admin dashboard. |

## Requirements
- Java 17
- Maven 3.9 or later
- Windows, macOS, or Linux

## Run on Windows
1. Extract the ZIP.
2. Open PowerShell in the extracted `CyberTrace-Full` directory (the directory containing `pom.xml`).
3. Run `./RUN-CYBERTRACE.ps1`.
4. Open `http://localhost:8080`.

Or run manually:

```powershell
mvn clean package
mvn spring-boot:run
```

The default H2 database is stored under `./data` and does not require separate database installation. Evidence files are stored under `./uploads`.

## Initial administrator
- Username: `admin`
- Initial password: `ChangeThisAdmin123!`

Change the initial password immediately after first login. Do not expose the application publicly with the starter credentials. The administrator seed is only created when no admin account exists.

## Optional integrations

### VirusTotal
Set the `VIRUSTOTAL_API_KEY` environment variable. On Windows, set it as a User environment variable, then open a new PowerShell terminal. The launcher loads the User-level value automatically. The scanner still works in fallback mode when the key is absent, but live VirusTotal reputation is unavailable.

### AI provider
Optional OpenAI-compatible Chat Completions configuration:
- `AI_API_KEY`
- `AI_BASE_URL` (default `https://api.openai.com/v1`)
- `AI_MODEL` (default `gpt-4o-mini`)

Without `AI_API_KEY`, email analysis uses explainable heuristics and the assistant provides guided investigation advice. Do not place secrets in source files, commit them, or paste them into chat.

### MySQL (optional)
The default profile uses H2. To use MySQL, create a database named `cybertrace`, set the MySQL credentials in `src/main/resources/application-mysql.properties`, and start with:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Do not commit real database credentials.

## Main pages
- `/` — Dashboard
- `/scan/url` — URL scanner
- `/scan/email` — Email analysis
- `/scan/intel` — IP/domain/hash intelligence
- `/assistant` — Investigation assistant
- `/evidence` — Evidence and chain of custody
- `/incidents` — Incident management and CSV export
- `/admin` — Administrator dashboard
- `/reports/scans/{id}.pdf` — Scan PDF report

Sign in is required for protected application pages. Registration creates a standard user account.

## Indicator handling
- IPv4/IPv6 values are detected as IP indicators.
- 32-, 40-, and 64-character hexadecimal values are detected as MD5, SHA-1, and SHA-256 hashes.
- Other valid hostnames are treated as domains.
- Accidental trailing dots and surrounding whitespace are normalized before lookup.

## Important limitations and safe use
- VirusTotal, DNS, RDAP, and geolocation lookups require network access and may be rate-limited, unavailable, or return no report. A `NOT_FOUND` or `NO_DETECTIONS` response does not prove an indicator is safe.
- Hash lookups query existing VirusTotal reports; this application does not upload file contents to VirusTotal.
- IP geolocation is approximate and should not be treated as a person's physical location.
- Heuristic scores and AI output are decision-support signals, not forensic conclusions. Validate findings and preserve original evidence.
- The evidence chain-of-custody history is application/database-backed. Production forensic deployment additionally requires immutable/offline backups, trusted timestamps, strict access controls, documented procedures, secure file storage, malware scanning, and legal review.
- Review security configuration, change the seeded admin password, configure TLS, and use managed secrets before deployment beyond a trusted local environment.

## Project structure
- `src/main/java/com/cybertrace/controller` — MVC controllers
- `src/main/java/com/cybertrace/model` — JPA entities
- `src/main/java/com/cybertrace/repository` — Spring Data repositories
- `src/main/java/com/cybertrace/service` — analysis, intelligence, evidence, AI, and reporting services
- `src/main/resources/templates` — Thymeleaf pages
- `src/main/resources/static` — frontend assets

Build from the folder containing `pom.xml` using `mvn clean package` before deployment.
