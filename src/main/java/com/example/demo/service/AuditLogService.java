package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dao.db2.AuditLog;
import com.example.demo.database.db2.AuditLogRepository;


@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // @Transactional
    public void createAuditLog(String userId) throws Exception {
        auditLogRepository.save(new AuditLog(userId));
        throw new Exception("123");
    }
}
