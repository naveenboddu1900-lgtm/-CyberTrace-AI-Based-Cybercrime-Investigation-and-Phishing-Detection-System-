package com.cybertrace.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class VirusTotalService {
    private static final String BASE_URL = "https://www.virustotal.com/api/v3";
    private final RestClient client = RestClient.builder().baseUrl(BASE_URL).build();
    @Value("${virustotal.api-key:}") private String apiKey;

    public record Result(boolean configured, String status, int malicious, int suspicious,
                         int harmless, int undetected, String message, String reportUrl) {}

    public Result checkUrl(String rawUrl) {
        if (!configured()) return notConfigured();
        String clean = rawUrl == null ? "" : rawUrl.trim();
        String id = Base64.getUrlEncoder().withoutPadding().encodeToString(clean.getBytes(StandardCharsets.UTF_8));
        try {
            JsonNode report;
            try { report = get("/urls/" + id); }
            catch (HttpClientErrorException.NotFound missing) {
                MultiValueMap<String,String> form = new LinkedMultiValueMap<>(); form.add("url", clean);
                JsonNode submitted = client.post().uri("/urls").header("x-apikey",apiKey)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).accept(MediaType.APPLICATION_JSON)
                    .body(form).retrieve().body(JsonNode.class);
                String analysisId = submitted == null ? null : submitted.path("data").path("id").asText(null);
                return new Result(true,"SUBMITTED",0,0,0,0,
                    "URL was not yet in the report database and has been submitted for analysis. Check again later.",
                    "https://www.virustotal.com/gui/url/"+id);
            }
            return result(report,"https://www.virustotal.com/gui/url/"+id);
        } catch (HttpClientErrorException e) { return apiError(e); }
        catch (Exception e) { return unavailable(); }
    }
    public Result checkDomain(String domain) { return lookup("/domains/"+domain.trim(),"https://www.virustotal.com/gui/domain/"+domain.trim()); }
    public Result checkIp(String ip) { return lookup("/ip_addresses/"+ip.trim(),"https://www.virustotal.com/gui/ip-address/"+ip.trim()); }
    public Result checkFileHash(String hash) { return lookup("/files/"+hash.trim(),"https://www.virustotal.com/gui/file/"+hash.trim()); }

    private Result lookup(String path,String reportUrl) {
        if (!configured()) return notConfigured();
        try { return result(get(path),reportUrl); }
        catch (HttpClientErrorException e) { return apiError(e); }
        catch (Exception e) { return unavailable(); }
    }
    private JsonNode get(String path) {
        return client.get().uri(path).header("x-apikey",apiKey).accept(MediaType.APPLICATION_JSON)
            .retrieve().body(JsonNode.class);
    }
    private Result result(JsonNode report,String reportUrl) {
        JsonNode stats=report==null?null:report.path("data").path("attributes").path("last_analysis_stats");
        int malicious=num(stats,"malicious"), suspicious=num(stats,"suspicious");
        int harmless=num(stats,"harmless"), undetected=num(stats,"undetected");
        String status=malicious>0?"MALICIOUS":suspicious>0?"SUSPICIOUS":"NO_DETECTIONS";
        return new Result(true,status,malicious,suspicious,harmless,undetected,
            malicious+" malicious, "+suspicious+" suspicious, "+harmless+" harmless, and "+undetected+" undetected engine results.",reportUrl);
    }
    private int num(JsonNode n,String f){return n==null?0:n.path(f).asInt(0);}
    private boolean configured(){return apiKey!=null&&!apiKey.isBlank();}
    private Result notConfigured(){return new Result(false,"NOT_CONFIGURED",0,0,0,0,"VirusTotal API key is not configured. Local features remain available.",null);}
    private Result unavailable(){return new Result(configured(),"API_ERROR",0,0,0,0,"VirusTotal could not be reached. Check the network and try again.",null);}
    private Result apiError(HttpClientErrorException e){
        int code=e.getStatusCode().value();
        String msg=switch(code){case 401,403->"VirusTotal rejected the API key or this account lacks permission.";case 404->"No VirusTotal report exists for this indicator.";case 429->"VirusTotal request quota/rate limit reached. Try later.";default->"VirusTotal returned HTTP "+code+".";};
        return new Result(true,code==404?"NOT_FOUND":"API_ERROR",0,0,0,0,msg,null);
    }
}
