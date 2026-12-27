# CyberTrace Advanced Edition — Release Notes

## Delivered
1. Refreshed responsive analyst dashboard and navigation.
2. Dedicated VirusTotal indicator lookup page for domains, IP addresses and MD5/SHA-1/SHA-256 hashes.
3. Persistent scan records and audit events for indicator lookups.
4. Expanded result view with engine counts and provider report link.
5. Retained existing URL scanning, email phishing analysis, assistant, incidents, evidence SHA-256 custody events and PDF reports.

## Routes
- `/` — Dashboard
- `/scan/url` — URL analysis
- `/scan/email` — Email analysis
- `/scan/intel` — Domain / IP / file-hash reputation
- `/assistant` — Investigation assistant
- `/incidents` — Incident management
- `/evidence` — Evidence and custody history
- `/admin` — Administrator dashboard
- `/reports/{id}` — PDF report for an authorized scan

## Windows build and run
From the folder containing `pom.xml`:
```powershell
$env:VIRUSTOTAL_API_KEY = [Environment]::GetEnvironmentVariable("VIRUSTOTAL_API_KEY", "User")
$env:AI_API_KEY = [Environment]::GetEnvironmentVariable("AI_API_KEY", "User")
mvn clean package
mvn spring-boot:run
```
Open `http://localhost:8080`.

## Demo inputs
- URL: `https://example.com`
- Domain: `example.com`
- IP: `8.8.8.8`
- Email: a controlled training sample that includes urgency, a credential request and a link. Do not send real credentials.
- File hash: use a known public test hash from a trusted malware-analysis training source; do not upload or execute malware for a classroom demo.

## Validation status
The archive was generated from the user-supplied source ZIP. The build was not executed in this environment. Run Maven locally and review any compile/runtime errors before presenting or deploying.


## Intelligence Upgrade
- Automatically recognizes IPv4/IPv6 values and MD5/SHA-1/SHA-256 hashes.
- Trims whitespace and trailing dots before lookup.
- Adds IP geolocation and network/ASN enrichment using ipwho.is.
- Adds DNS A, AAAA, MX and NS lookups using Cloudflare DNS-over-HTTPS.
- Adds domain registration event/handle enrichment using RDAP.
- Persists enrichment findings in the scan record so they are included in the PDF report.
- Corrects the PDF report link to the controller's `/reports/scans/{id}.pdf` route.
- External enrichment services are best-effort; unavailable providers do not stop the VirusTotal lookup.
