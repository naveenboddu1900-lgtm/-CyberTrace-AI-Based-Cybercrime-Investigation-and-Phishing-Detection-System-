package com.cybertrace.controller;
import com.cybertrace.repository.ScanRepository;import com.cybertrace.service.PdfReportService;
import org.springframework.http.*;import org.springframework.security.core.Authentication;import org.springframework.stereotype.Controller;import org.springframework.web.bind.annotation.*;
@Controller public class ReportController {
 private final ScanRepository scans;private final PdfReportService pdf;
 public ReportController(ScanRepository scans,PdfReportService pdf){this.scans=scans;this.pdf=pdf;}
 @GetMapping("/reports/scans/{id}.pdf") @ResponseBody ResponseEntity<byte[]> report(@PathVariable Long id,Authentication auth)throws Exception{
  var scan=scans.findById(id).orElseThrow();
  if(!auth.getName().equals(scan.getSubmittedBy())&&!auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")))return ResponseEntity.status(403).build();
  byte[] bytes=pdf.create(scan);
  return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=cybertrace-scan-"+id+".pdf").body(bytes);
 }
}
