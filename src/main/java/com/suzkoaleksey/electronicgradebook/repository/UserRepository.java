package com.suzkoaleksey.electronicgradebook.repository;

import com.suzkoaleksey.electronicgradebook.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}