package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.db2.AuditLog;
import com.example.demo.db2.AuditLogRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void createAuditLog(String userId) throws Exception {
        auditLogRepository.save(new AuditLog(userId));
        // Intentional failure AFTER the save: demonstrates that Atomikos
        // rolls back the already-saved user in database 1 as well.
        // Comment this line out to see the happy path (commit to both databases).
        throw new Exception("Simulated failure to demonstrate distributed rollback");
    }

}
