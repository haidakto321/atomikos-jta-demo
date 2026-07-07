package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.db1.User;

import jakarta.transaction.Transactional;

@Service
public class ProcessService {

    private final UserService userService;
    private final AuditLogService auditLogService;

    public ProcessService(UserService userService, AuditLogService auditLogService) {
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    /**
     * One JTA transaction spanning both databases:
     * step 1 writes to database 1, step 2 writes to database 2.
     * If step 2 fails, Atomikos rolls back step 1 as well.
     */
    @Transactional(rollbackOn = Exception.class)
    public void execute(String userName) throws Exception {
        // Step 1: database 1
        User newUser = userService.createUser(userName);

        // Step 2: database 2
        auditLogService.createAuditLog(newUser.getUserId().toString());
    }

}
