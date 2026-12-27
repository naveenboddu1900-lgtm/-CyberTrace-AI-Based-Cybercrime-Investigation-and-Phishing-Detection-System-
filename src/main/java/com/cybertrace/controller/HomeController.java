package com.cybertrace.controller;
import com.cybertrace.repository.*; import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.GetMapping;
@Controller public class HomeController {
 private final ScanRepository scans;private final IncidentRepository incidents;private final EvidenceRepository evidence;
 public HomeController(ScanRepository s,IncidentRepository i,EvidenceRepository e){scans=s;incidents=i;evidence=e;}
 @GetMapping("/")String home(Model m){m.addAttribute("scanCount",scans.count());m.addAttribute("incidentCount",incidents.count());m.addAttribute("evidenceCount",evidence.count());m.addAttribute("highCount",scans.countByRiskLevel("HIGH"));return "dashboard";}
}
