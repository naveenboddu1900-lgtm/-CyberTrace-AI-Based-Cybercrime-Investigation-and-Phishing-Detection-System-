package com.cybertrace.repository;
import com.cybertrace.model.EvidenceEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EvidenceEventRepository extends JpaRepository<EvidenceEvent,Long> {
 List<EvidenceEvent> findByEvidenceIdOrderByEventTimeDesc(Long evidenceId);
}
