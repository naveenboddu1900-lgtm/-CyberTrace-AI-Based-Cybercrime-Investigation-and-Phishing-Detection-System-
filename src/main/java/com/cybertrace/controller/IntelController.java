package com.cybertrace.controller;

import com.cybertrace.model.ScanResult;
import com.cybertrace.repository.ScanRepository;
import com.cybertrace.service.AuditService;
import com.cybertrace.service.IntelEnrichmentService;
import com.cybertrace.service.VirusTotalService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class IntelController {
    private final VirusTotalService virusTotal;
    private final IntelEnrichmentService enrichment;
    private final ScanRepository scans;
    private final AuditService audit;

    public IntelController(VirusTotalService virusTotal, IntelEnrichmentService enrichment,
                           ScanRepository scans, AuditService audit) {
        this.virusTotal = virusTotal;
        this.enrichment = enrichment;
        this.scans = scans;
        this.audit = audit;
    }

    @GetMapping("/scan/intel")
    public String page() { return "intel-scanner"; }

    @PostMapping("/scan/intel")
    public String scan(@RequestParam String indicator, @RequestParam(required = false) String indicatorType,
                       Authentication auth, Model model) {
        String value = indicator == null ? "" : indicator.trim();
        while (value.endsWith(".")) value = value.substring(0, value.length() - 1);
        String type = indicatorType == null ? "" : indicatorType.trim().toUpperCase();

        if (value.isBlank()) return error(model, "Enter an indicator value.");
        if (isIpAddress(value)) type = "IP";
        else if (value.matches("(?i)([a-f0-9]{32}|[a-f0-9]{40}|[a-f0-9]{64})")) type = "HASH";
        else if (type.equals("IP") || type.equals("HASH")) return error(model, "The value does not match the selected IP address or file hash format.");
        else type = "DOMAIN";

        if (!Set.of("DOMAIN", "IP", "HASH").contains(type)) return error(model, "Enter a valid domain, IP address or file hash.");
        if (type.equals("DOMAIN") && !validDomain(value)) return error(model, "Enter a valid domain name, such as example.com.");
        if (type.equals("HASH") && !value.matches("(?i)([a-f0-9]{32}|[a-f0-9]{40}|[a-f0-9]{64})")) return error(model, "File hash must be a valid MD5, SHA-1 or SHA-256 hexadecimal value.");

        VirusTotalService.Result vt = switch (type) {
            case "DOMAIN" -> virusTotal.checkDomain(value);
            case "IP" -> virusTotal.checkIp(value);
            default -> virusTotal.checkFileHash(value);
        };
        List<String> findings = new ArrayList<>();
        findings.add("VirusTotal: " + vt.status() + ". " + vt.message());
        if (type.equals("IP")) findings.addAll(enrichment.enrichIp(value));
        if (type.equals("DOMAIN")) findings.addAll(enrichment.enrichDomain(value));

        int score = Math.min(100, vt.malicious() * 20 + vt.suspicious() * 10);
        String level = score >= 60 ? "HIGH" : score >= 20 ? "MEDIUM" : "LOW";
        ScanResult scan = new ScanResult();
        scan.setScanType(type);
        scan.setInputValue(value);
        scan.setRiskScore(score);
        scan.setRiskLevel(level);
        scan.setReasons(String.join("\n", findings));
        scan.setSubmittedBy(auth.getName());
        scans.save(scan);
        audit.log(auth.getName(), "SCAN_" + type, "Threat intelligence lookup: " + level);
        model.addAttribute("scan", scan);
        model.addAttribute("virusTotal", vt);
        model.addAttribute("reasons", List.of(findings.get(0)));
        model.addAttribute("enrichment", findings.size() > 1 ? findings.subList(1, findings.size()) : List.of());
        model.addAttribute("aiExplanation", null);
        return "scan-result";
    }

    private String error(Model model, String message) {
        model.addAttribute("error", message);
        return "intel-scanner";
    }

    private boolean validDomain(String domain) {
        if (domain.length() > 253 || !domain.contains(".")) return false;
        for (String label : domain.split("\\.")) {
            if (label.isBlank() || label.length() > 63 || !label.matches("(?i)[a-z0-9](?:[a-z0-9-]*[a-z0-9])?")) return false;
        }
        return true;
    }

    private boolean isIpAddress(String value) {
        if (!value.matches("[0-9a-fA-F:.]+")) return false;
        try {
            InetAddress address = InetAddress.getByName(value);
            return address.getHostAddress() != null && (value.contains(".") || value.contains(":"));
        } catch (Exception e) { return false; }
    }
}
