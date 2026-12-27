# CyberTrace
### AI-Based Cybercrime Investigation and Phishing Detection System

CyberTrace is a Java Spring Boot-based cybersecurity investigation platform designed to analyze suspicious URLs, IP addresses, domains, file hashes, and email content. It combines threat intelligence, optional AI-assisted analysis, digital evidence management, and investigation reporting in one web application.

## Features

### 1. User Authentication
- User registration and login
- Password encryption
- Role-based access

### 2. Security Dashboard
- Investigation overview
- Scan statistics
- Scan history
- Threat monitoring

### 3. Threat Intelligence Scanner
- URL scanning
- IP address analysis
- Domain intelligence
- File hash lookup
- VirusTotal API integration
- IP geolocation enrichment
- DNS records and RDAP information

### 4. AI Email Analysis
- Suspicious email analysis
- Phishing indicator identification
- Risk assessment
- Optional LLM integration

### 5. Investigation Assistant
- Investigation-related questions
- AI-assisted analysis when configured
- Heuristic fallback when an AI provider is unavailable

### 6. Digital Evidence Management
- Evidence uploads
- SHA-256 integrity verification
- Evidence event history
- Chain-of-custody records

### 7. Incident Management
- Investigation incident records
- Incident tracking
- Audit history

### 8. Investigation Reports
- PDF report generation
- Scan findings
- Threat intelligence summaries

### 9. Administration
- Admin dashboard
- User and investigation overview
- Security activity monitoring

## Technologies Used

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend | Spring Boot 3.5.7 |
| Frontend | HTML, CSS, Thymeleaf, JavaScript |
| Database | H2 / MySQL |
| ORM | Spring Data JPA |
| Authentication | Spring Security |
| Threat Intelligence | VirusTotal API v3 |
| AI Integration | Optional OpenAI-compatible API |
| PDF Generation | Apache PDFBox |
| Build Tool | Apache Maven |

## Project Structure

```text
CyberTrace-Full/
├── src/
│   └── main/
│       ├── java/com/cybertrace/
│       │   ├── controller/
│       │   ├── model/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── static/
│           ├── templates/
│           └── application.properties
├── pom.xml
├── README.md
└── RUN-CYBERTRACE.ps1
```

## Requirements

- Java JDK 17
- Apache Maven 3.9 or later
- Internet connection for external threat intelligence services
- VirusTotal API key for VirusTotal lookups

## Installation and Execution

Clone the repository:

```bash
git clone https://github.com/naveenboddu1900-lgtm/-CyberTrace-AI-Based-Cybercrime-Investigation-and-Phishing-Detection-System-.git
```

Open the project directory containing `pom.xml`.

Configure the VirusTotal API key as a Windows user environment variable:

```powershell
[Environment]::SetEnvironmentVariable("VIRUSTOTAL_API_KEY", "YOUR_API_KEY", "User")
```

Restart PowerShell, then run:

```powershell
mvn clean package
mvn spring-boot:run
```

Open the application:

- Application: http://localhost:8080
- Registration: http://localhost:8080/register
- Login: http://localhost:8080/login

The default project configuration uses H2. MySQL configuration is also provided.

## Environment Configuration

| Variable | Purpose |
|---|---|
| `VIRUSTOTAL_API_KEY` | VirusTotal threat intelligence |
| `AI_API_KEY` | Optional AI provider authentication |
| `AI_BASE_URL` | Optional AI API endpoint |
| `AI_MODEL` | Optional AI model selection |

Never upload API keys, passwords, or private configuration files to GitHub.

## Important Notes

- AI-assisted features require a valid configured AI provider. Heuristic fallback may be used otherwise.
- VirusTotal, DNS, RDAP, and geolocation results depend on external service availability and rate limits.
- File hash lookup checks available intelligence reports; it does not upload binary files for analysis.
- Evidence integrity verification uses SHA-256 and application-managed evidence records. It is not a substitute for independently secured forensic storage.

## Project Objective

The objective of CyberTrace is to provide an integrated platform that helps users investigate potential cyber threats, identify phishing indicators, collect digital evidence, and generate structured investigation reports.

## Future Enhancements

- Additional threat intelligence providers
- Advanced phishing detection models
- Network traffic analysis
- Automated incident correlation
- More detailed forensic reporting
- Real-time threat monitoring

## Author

**CyberTrace Project**

### License

No license has been specified yet. All rights and reuse permissions remain subject to the repository owner's choice of license.
