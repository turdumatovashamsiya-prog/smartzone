package com.smartzone.dao;

import com.smartzone.model.Role;
import com.smartzone.model.User;

import java.util.Optional;

public interface UserDao extends CrudDao<User, Long> {
    Optional<User> findByUsername(String username);

    /** E-mail is compared without case. */
    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}
