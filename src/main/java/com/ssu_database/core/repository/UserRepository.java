package com.ssu_database.core.repository;

import com.ssu_database.core.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByName(String name);

    Optional<User> findByCognitoUserId(String cognitoUserId);

    boolean existsBySubdomain(String subdomain);

    boolean existsByEmail(String email);

    boolean existsByCognitoUserId(String cognitoUserId);

}
