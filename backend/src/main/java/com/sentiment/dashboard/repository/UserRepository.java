package com.sentiment.dashboard.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.sentiment.dashboard.enums.Role;
import com.sentiment.dashboard.model.User;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUserId(String userId);

    Optional<User> findByClientId(String clientId);

    List<User> findByRole(Role role);

    boolean existsByEmail(String email);

    boolean existsByUserId(String userId);

    boolean existsByClientId(String clientId);
}