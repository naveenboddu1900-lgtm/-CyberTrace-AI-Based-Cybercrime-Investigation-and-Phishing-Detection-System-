package com.cybertrace.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String actor; private String action; @Column(length=2000) private String details;
 private LocalDateTime eventTime=LocalDateTime.now();
 public AuditLog(){} public AuditLog(String a,String b,String c){actor=a;action=b;details=c;}
 public Long getId(){return id;} public String getActor(){return actor;} public String getAction(){return action;}
 public String getDetails(){return details;} public LocalDateTime getEventTime(){return eventTime;}
}
