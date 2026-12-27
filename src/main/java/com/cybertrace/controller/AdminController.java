package com.cybertrace.controller;
import com.cybertrace.repository.*;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.GetMapping;
@Controller public class AdminController {
 private final UserRepository users;private final ScanRepository scans;private final IncidentRepository incidents;private final EvidenceRepository evidence;private final AuditRepository audit;
 public AdminController(UserRepository u,ScanRepository s,IncidentRepository i,EvidenceRepository e,AuditRepository a){users=u;scans=s;incidents=i;evidence=e;audit=a;}
 @GetMapping("/admin")String admin(Model m){
  var all=scans.findAll();m.addAttribute("users",users.findAll());m.addAttribute("scans",all);m.addAttribute("incidents",incidents.findAll());m.addAttribute("evidence",evidence.findAll());m.addAttribute("logs",audit.findAll());
  m.addAttribute("highCount",scans.countByRiskLevel("HIGH"));
  m.addAttribute("lowCount",all.stream().filter(x->"LOW".equals(x.getRiskLevel())).count());
  m.addAttribute("mediumCount",all.stream().filter(x->"MEDIUM".equals(x.getRiskLevel())).count());
  m.addAttribute("urlCount",all.stream().filter(x->"URL".equals(x.getScanType())).count());
  m.addAttribute("emailCount",all.stream().filter(x->"EMAIL".equals(x.getScanType())).count());
  return "admin";
 }
}
