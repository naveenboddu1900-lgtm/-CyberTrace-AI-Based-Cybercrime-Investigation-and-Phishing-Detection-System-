package com.cybertrace.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class EvidenceEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long evidenceId; private String actor; private String action;
 @Column(length=1000) private String details; private String sha256;
 private LocalDateTime eventTime=LocalDateTime.now();
 public EvidenceEvent() {}
 public EvidenceEvent(Long evidenceId,String actor,String action,String details,String sha256){this.evidenceId=evidenceId;this.actor=actor;this.action=action;this.details=details;this.sha256=sha256;}
 public Long getId(){return id;} public Long getEvidenceId(){return evidenceId;} public String getActor(){return actor;}
 public String getAction(){return action;} public String getDetails(){return details;} public String getSha256(){return sha256;} public LocalDateTime getEventTime(){return eventTime;}
}
