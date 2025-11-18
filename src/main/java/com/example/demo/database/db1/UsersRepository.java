package com.example.demo.database.db1;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.dao.db1.User;

@Repository
public interface UsersRepository extends JpaRepository<User, Integer> {

}