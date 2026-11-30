package org.system.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.system.model.User;

import java.util.Optional;


public interface UserDao extends JpaRepository<User, String> {
    Optional<User> findByAccount(String account);
}
