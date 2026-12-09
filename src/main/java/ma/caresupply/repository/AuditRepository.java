package ma.caresupply.repository;

import ma.caresupply.model.audit.AuditOperation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditOperation , Long> {
}
