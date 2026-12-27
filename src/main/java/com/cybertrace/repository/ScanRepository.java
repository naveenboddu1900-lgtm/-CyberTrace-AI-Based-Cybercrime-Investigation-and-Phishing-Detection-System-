package com.cybertrace.repository;
import com.cybertrace.model.ScanResult; import org.springframework.data.jpa.repository.JpaRepository;
public interface ScanRepository extends JpaRepository<ScanResult,Long>{long countByRiskLevel(String riskLevel);}
