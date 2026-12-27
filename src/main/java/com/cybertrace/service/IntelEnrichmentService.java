package com.cybertrace.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.ArrayList;
import java.util.List;

@Service
public class IntelEnrichmentService {
    private final RestClient http = RestClient.builder().build();

    public List<String> enrichIp(String ip) {
        List<String> findings = new ArrayList<>();
        try {
            JsonNode data = http.get().uri("https://ipwho.is/{ip}", ip)
                    .accept(MediaType.APPLICATION_JSON).retrieve().body(JsonNode.class);
            if (data != null && data.path("success").asBoolean(false)) {
                add(findings, "Geolocation: " + join(data.path("city").asText(), data.path("region").asText(), data.path("country").asText()));
                add(findings, "Coordinates: " + data.path("latitude").asText("unknown") + ", " + data.path("longitude").asText("unknown"));
                add(findings, "Network/ISP: " + data.path("connection").path("isp").asText("unknown"));
                add(findings, "ASN: " + data.path("connection").path("asn").asText("unknown"));
                add(findings, "Timezone: " + data.path("timezone").path("id").asText("unknown"));
            } else {
                findings.add("Geolocation: unavailable for this address or provider returned no data.");
            }
        } catch (Exception e) {
            findings.add("Geolocation: lookup unavailable; VirusTotal results are shown separately.");
        }
        return findings;
    }

    public List<String> enrichDomain(String domain) {
        List<String> findings = new ArrayList<>();
        for (String type : List.of("A", "AAAA", "MX", "NS")) {
            try {
                JsonNode data = http.get().uri(uri -> uri.scheme("https").host("cloudflare-dns.com")
                                .path("/dns-query").queryParam("name", domain).queryParam("type", type).build())
                        .accept(MediaType.APPLICATION_JSON).retrieve().body(JsonNode.class);
                List<String> answers = new ArrayList<>();
                if (data != null && data.path("Answer").isArray()) {
                    data.path("Answer").forEach(a -> answers.add(a.path("data").asText()));
                }
                findings.add("DNS " + type + ": " + (answers.isEmpty() ? "no records returned" : String.join(", ", answers)));
            } catch (Exception e) {
                findings.add("DNS " + type + ": lookup unavailable.");
            }
        }
        try {
            JsonNode rdap = http.get().uri("https://rdap.org/domain/{domain}", domain)
                    .accept(MediaType.APPLICATION_JSON).retrieve().body(JsonNode.class);
            if (rdap != null) {
                String handle = rdap.path("handle").asText("");
                if (!handle.isBlank()) findings.add("RDAP domain handle: " + handle);
                JsonNode events = rdap.path("events");
                if (events.isArray()) events.forEach(event -> {
                    String action = event.path("eventAction").asText("");
                    String date = event.path("eventDate").asText("");
                    if (!action.isBlank() && !date.isBlank()) findings.add("RDAP " + action + ": " + date);
                });
                if (findings.stream().noneMatch(s -> s.startsWith("RDAP"))) findings.add("RDAP: registration response received; registrar details may be redacted.");
            }
        } catch (Exception e) {
            findings.add("RDAP: registration lookup unavailable or unsupported by the registry.");
        }
        return findings;
    }

    private void add(List<String> out, String value) { if (value != null && !value.isBlank()) out.add(value); }
    private String join(String... values) {
        return java.util.Arrays.stream(values).filter(v -> v != null && !v.isBlank()).collect(java.util.stream.Collectors.joining(", "));
    }
}
