package com.cybertrace.controller;
import com.cybertrace.model.Incident;import com.cybertrace.repository.IncidentRepository;import com.cybertrace.service.AuditService;
import org.springframework.security.core.Authentication;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;
@Controller public class IncidentController {
 private final IncidentRepository repo;private final AuditService audit;
 public IncidentController(IncidentRepository r,AuditService a){repo=r;audit=a;}
 @GetMapping("/incidents")String list(Model m){m.addAttribute("items",repo.findAll());return "incidents";}
 @PostMapping("/incidents")String create(@RequestParam String title,@RequestParam String description,@RequestParam String severity,Authentication auth){Incident i=new Incident();i.setTitle(title);i.setDescription(description);i.setSeverity(severity);i.setCreatedBy(auth.getName());repo.save(i);audit.log(auth.getName(),"INCIDENT_CREATED","Incident #"+i.getId());return "redirect:/incidents";}
 @PostMapping("/incidents/{id}/status")String status(@PathVariable Long id,@RequestParam String status,Authentication auth){repo.findById(id).ifPresent(i->{i.setStatus(status);i.touch();repo.save(i);audit.log(auth.getName(),"INCIDENT_STATUS","Incident #"+id+" -> "+status);});return "redirect:/incidents";}
 @GetMapping("/reports/incidents.csv")@ResponseBody String csv(){StringBuilder b=new StringBuilder("id,title,severity,status,createdBy,createdAt\n");for(Incident i:repo.findAll())b.append(i.getId()).append(",\"").append(safe(i.getTitle())).append("\",").append(i.getSeverity()).append(",").append(i.getStatus()).append(",").append(i.getCreatedBy()).append(",").append(i.getCreatedAt()).append("\n");return b.toString();}
 private String safe(String s){return s==null?"":s.replace("\"","\"\"").replace("\n"," ");}
}
