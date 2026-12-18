package com.example.usermanagement.repository;
import com.example.usermanagement.entity.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Optional<User> findByIdAndDeletedFalse(Long id);
    Optional<User> findByEmailIgnoreCaseAndDeletedFalse(String email);

    Page<User> findByDeletedFalse(Pageable pageable);

    @Query("""
        SELECT u FROM User u
        WHERE u.deleted = false AND (
            LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(u.phoneNumber) LIKE LOWER(CONCAT('%', :search, '%'))
        )
    """)
    Page<User> searchActiveUsers(@Param("search") String search, Pageable pageable);
}