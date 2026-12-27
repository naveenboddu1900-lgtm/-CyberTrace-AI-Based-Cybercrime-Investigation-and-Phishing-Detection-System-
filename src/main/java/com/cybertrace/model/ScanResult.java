package com.cybertrace.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class ScanResult {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String scanType; @Column(length=5000) private String inputValue;
 private int riskScore; private String riskLevel; @Column(length=4000) private String reasons;
 private LocalDateTime createdAt=LocalDateTime.now(); private String submittedBy;
 public Long getId(){return id;} public String getScanType(){return scanType;} public void setScanType(String v){scanType=v;}
 public String getInputValue(){return inputValue;} public void setInputValue(String v){inputValue=v;}
 public int getRiskScore(){return riskScore;} public void setRiskScore(int v){riskScore=v;}
 public String getRiskLevel(){return riskLevel;} public void setRiskLevel(String v){riskLevel=v;}
 public String getReasons(){return reasons;} public void setReasons(String v){reasons=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public String getSubmittedBy(){return submittedBy;} public void setSubmittedBy(String v){submittedBy=v;}
}
