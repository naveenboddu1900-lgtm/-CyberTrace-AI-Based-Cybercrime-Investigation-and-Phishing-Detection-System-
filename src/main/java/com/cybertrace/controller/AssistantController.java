package com.cybertrace.controller;
import com.cybertrace.repository.ScanRepository;import com.cybertrace.service.AiService;
import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;
@Controller public class AssistantController {
 private final ScanRepository scans; private final AiService ai;
 public AssistantController(ScanRepository s,AiService ai){scans=s;this.ai=ai;}
 @GetMapping("/assistant")String page(Model m){m.addAttribute("aiConfigured",ai.configured());return "assistant";}
 @PostMapping("/assistant")String ask(@RequestParam String question,Model m){
  m.addAttribute("question",question);m.addAttribute("answer",ai.investigate(question));m.addAttribute("recent",scans.findAll());m.addAttribute("aiConfigured",ai.configured());return "assistant";
 }
}
