# CyberTrace — System workflow and development tracker

## End-to-end workflow

1. An investigator registers or signs in. Spring Security authenticates the account and checks its role.
2. The dashboard links to URL scanning, email scanning, evidence, incidents and the investigation assistant.
3. URL/email input is analyzed by the local heuristic engine. The result contains a 0–100 score, LOW/MEDIUM/HIGH level and reason list.
4. Evidence uploads are stored under the configured upload directory. SHA-256 is calculated from the uploaded bytes and stored with metadata.
5. Investigators can create incidents, set severity/status and export incident records as CSV.
6. The assistant currently provides guided investigation recommendations. It is not yet connected to an LLM and does not automatically ingest every scan.
7. Scan, evidence and incident actions are recorded in the audit log. Data is persisted through Spring Data JPA.
8. The administrator dashboard is restricted to the ADMIN role and displays users, scans, incidents, evidence and audit events.

## Example URL

Input: `http://secure-account-verify.example.test/login`

The current heuristic scanner detects:
- HTTP rather than HTTPS: +20
- Credential-related terms (`secure`, `verify`, `login`): +15

Expected local result: score 35/100, MEDIUM, with explanatory reasons. This is a demonstration of heuristic scoring only. `.example.test` is a reserved example domain; the result does not establish that a real website is malicious.

## Data flow

`Investigator -> Spring Security -> Dashboard -> URL/Email scanner -> ScanResult -> JPA database`

`Investigator -> Evidence upload -> SHA-256 calculation -> Evidence metadata + file storage`

`Investigator -> Incident management -> Incident records -> CSV export`

`Admin -> role-protected admin dashboard -> users / scans / incidents / evidence / audit logs`

## Database configuration

The project starts with a local H2 file database so it can run without preconfigured MySQL credentials. MySQL settings are provided in `application-mysql.properties`. Set your own password there and activate the `mysql` profile when MySQL is installed and running.

## Development tracker

| Phase | Scope | Current package status |
|---|---|---|
| 1 | Java, Maven, Spring Boot and VS Code setup | Project configured |
| 2 | MySQL schema and persistence | JPA entities/repositories included; H2 default, MySQL profile provided |
| 3 | Login, registration and roles | Included with BCrypt and Spring Security |
| 4 | Dashboard interface | Included |
| 5 | URL threat scanner | Local heuristic scanner included; external reputation API pending |
| 6 | Phishing email detector | Local heuristic scanner included |
| 7 | Evidence management | Upload and SHA-256 metadata included |
| 8 | AI investigation assistant | Guided rule-based assistant included; LLM integration pending |
| 9 | Reports and admin dashboard | Incident tracking, CSV export and admin dashboard included |
| 10 | Testing and deployment | Must be built, tested and security-reviewed in the target environment |

## Required Maven dependencies

- Spring Web
- Spring Boot DevTools
- Spring Data JPA
- MySQL Driver
- Spring Security
- Thymeleaf
- Validation
- H2 Database (default local run)
- Spring Boot Test

## Production-readiness notes

Before real deployment, change the seeded administrator password, use environment variables/secrets for database credentials, configure HTTPS, restrict upload access, add malware scanning and retention controls, validate external API responses, add rate limiting and CSRF-aware forms, and test authorization and file handling. Heuristic scores are triage signals, not definitive threat verdicts.
