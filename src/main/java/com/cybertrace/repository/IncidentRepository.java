package com.cybertrace.repository;
import com.cybertrace.model.Incident; import org.springframework.data.jpa.repository.JpaRepository;
public interface IncidentRepository extends JpaRepository<Incident,Long>{long countByStatus(String status);}
