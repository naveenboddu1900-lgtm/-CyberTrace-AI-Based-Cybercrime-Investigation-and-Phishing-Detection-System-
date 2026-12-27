package com.cybertrace.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class Evidence {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String originalName; private String storedName; private String sha256; private long sizeBytes;
 private String uploadedBy; private LocalDateTime uploadedAt=LocalDateTime.now(); private Long incidentId;
 public Long getId(){return id;} public String getOriginalName(){return originalName;} public void setOriginalName(String v){originalName=v;}
 public String getStoredName(){return storedName;} public void setStoredName(String v){storedName=v;}
 public String getSha256(){return sha256;} public void setSha256(String v){sha256=v;}
 public long getSizeBytes(){return sizeBytes;} public void setSizeBytes(long v){sizeBytes=v;}
 public String getUploadedBy(){return uploadedBy;} public void setUploadedBy(String v){uploadedBy=v;}
 public LocalDateTime getUploadedAt(){return uploadedAt;} public Long getIncidentId(){return incidentId;} public void setIncidentId(Long v){incidentId=v;}
}
