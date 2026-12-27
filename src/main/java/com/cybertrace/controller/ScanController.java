package com.cybertrace.controller;
import com.cybertrace.model.ScanResult;
import com.cybertrace.repository.ScanRepository;
import com.cybertrace.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class ScanController {
 private final ThreatAnalysisService analyzer; private final ScanRepository repo; private final AuditService audit;
 private final VirusTotalService virusTotal; private final AiService ai;
 public ScanController(ThreatAnalysisService a,ScanRepository r,AuditService l,VirusTotalService v,AiService ai){analyzer=a;repo=r;audit=l;virusTotal=v;this.ai=ai;}
 @GetMapping("/scan/url")String url(){return "url-scanner";}
 @GetMapping("/scan/email")String email(){return "email-scanner";}
 @PostMapping("/scan/url")String scanUrl(@RequestParam String url,Authentication auth,Model m){VirusTotalService.Result vt=virusTotal.checkUrl(url);return result("URL",url,analyzer.url(url),auth,m,vt,null);}
 @PostMapping("/scan/email")String scanEmail(@RequestParam String email,Authentication auth,Model m){
  ThreatAnalysisService.Analysis a=analyzer.email(email);
  String explanation=ai.analyzeEmail(email,"Heuristic risk score: "+a.score()+"/100 ("+a.level()+"). Indicators: "+String.join("; ",a.reasons()));
  return result("EMAIL",email,a,auth,m,null,explanation);
 }
 private String result(String type,String input,ThreatAnalysisService.Analysis a,Authentication auth,Model m,VirusTotalService.Result vt,String aiExplanation){
  ScanResult x=new ScanResult();x.setScanType(type);x.setInputValue(input);x.setRiskScore(a.score());x.setRiskLevel(a.level());x.setReasons(String.join("\n",a.reasons()));x.setSubmittedBy(auth.getName());repo.save(x);
  audit.log(auth.getName(),"SCAN_"+type,"Risk "+a.level()+" score "+a.score());
  m.addAttribute("scan",x);m.addAttribute("reasons",a.reasons());m.addAttribute("virusTotal",vt);m.addAttribute("aiExplanation",aiExplanation);return "scan-result";
 }
}
