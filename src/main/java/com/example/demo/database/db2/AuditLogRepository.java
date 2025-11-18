package com.example.demo.database.db2;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.dao.db2.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Integer>  {
    
}
