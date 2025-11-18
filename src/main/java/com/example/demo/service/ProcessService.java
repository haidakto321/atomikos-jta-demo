package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.db1.User;
import jakarta.transaction.Transactional;

@Service
public class ProcessService {
    @Autowired
    UserService userService;

    @Autowired
    AuditLogService auditLogService;

    @Transactional(rollbackOn = Exception.class)
    public void execute(String userName) throws Exception { 
        
        // Commit to database 1
        User newUser = userService.createUser(userName);

        // Commit to database 2
        auditLogService.createAuditLog(newUser.getUserId().toString());
    }
    
}
