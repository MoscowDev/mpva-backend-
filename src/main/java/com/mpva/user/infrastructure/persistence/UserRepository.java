package com.mpva.user.infrastructure.persistence;

import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.security.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByEmailAndDeletedFalse(String email);

    Optional<User> findByIdAndDeletedFalse(String id);

    boolean existsByEmailAndDeletedFalse(String email);

    boolean existsByPhoneNumberAndDeletedFalse(String phoneNumber);

    Page<User> findAllByDeletedFalse(Pageable pageable);

    Page<User> findAllByStatusAndDeletedFalse(UserStatus status, Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r = :role AND u.deleted = false")
    Page<User> findAllByRole(@Param("role") Role role, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE u.deleted = false AND u.status = :status")
    long countByStatus(@Param("status") UserStatus status);
}
