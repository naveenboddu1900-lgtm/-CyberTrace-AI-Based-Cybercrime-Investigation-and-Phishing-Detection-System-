package com.cybertrace.service;
import com.cybertrace.model.AuditLog; import com.cybertrace.repository.AuditRepository;
import org.springframework.stereotype.Service;
@Service public class AuditService {
 private final AuditRepository repo; public AuditService(AuditRepository r){repo=r;}
 public void log(String actor,String action,String details){repo.save(new AuditLog(actor,action,details));}
}
