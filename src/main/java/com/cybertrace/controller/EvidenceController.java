package com.cybertrace.controller;
import com.cybertrace.repository.EvidenceRepository;import com.cybertrace.repository.EvidenceEventRepository;import com.cybertrace.service.*;
import org.springframework.security.core.Authentication;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;
@Controller public class EvidenceController {
 private final EvidenceService service;private final EvidenceRepository repo;private final EvidenceEventRepository events;private final AuditService audit;
 public EvidenceController(EvidenceService s,EvidenceRepository r,EvidenceEventRepository events,AuditService a){service=s;repo=r;this.events=events;audit=a;}
 @GetMapping("/evidence")String page(Model m){m.addAttribute("items",repo.findAll());m.addAttribute("events",events.findAll());return "evidence";}
 @PostMapping("/evidence")String upload(@RequestParam("file")MultipartFile file,Authentication auth,Model m){try{var e=service.save(file,auth.getName());audit.log(auth.getName(),"EVIDENCE_UPLOAD","Evidence #"+e.getId()+" SHA-256 "+e.getSha256());m.addAttribute("success","Evidence uploaded, hashed and added to chain-of-custody history.");}catch(Exception ex){m.addAttribute("error",ex.getMessage());}m.addAttribute("items",repo.findAll());m.addAttribute("events",events.findAll());return "evidence";}
 @PostMapping("/evidence/{id}/verify")String verify(@PathVariable Long id,Authentication auth,Model m){
  try{var e=repo.findById(id).orElseThrow();boolean ok=service.verify(e,auth.getName());m.addAttribute(ok?"success":"error",ok?"Integrity verified: SHA-256 matches.":"Integrity check failed: file missing or hash mismatch.");}
  catch(Exception ex){m.addAttribute("error","Verification failed: "+ex.getMessage());}
  m.addAttribute("items",repo.findAll());m.addAttribute("events",events.findAll());return "evidence";
 }
}
