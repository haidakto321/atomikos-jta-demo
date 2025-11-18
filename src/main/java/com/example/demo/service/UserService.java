package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dao.db1.User;
import com.example.demo.database.db1.UsersRepository;

@Service
public class UserService {
    private final UsersRepository usersRepository;

    public UserService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    public User createUser(String name) {
        return usersRepository.save(new User(name));
    }
}
