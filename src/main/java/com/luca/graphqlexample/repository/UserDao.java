package com.luca.graphqlexample.repository;

import com.luca.graphqlexample.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDao extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
