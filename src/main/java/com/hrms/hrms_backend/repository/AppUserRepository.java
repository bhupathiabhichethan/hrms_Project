package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByEmailAndDeletedAtIsNull(String email);

    Optional<AppUser> findByUsernameAndDeletedAtIsNull(String username);

    boolean existsByEmailAndDeletedAtIsNull(String email);

    boolean existsByUsernameAndDeletedAtIsNull(String username);

    Optional<AppUser> findByEmployeeIdAndDeletedAtIsNull(UUID employeeId);

    boolean existsByEmployeeIdAndDeletedAtIsNull(UUID employeeId);

    List<AppUser> findByRoleAndActiveTrueAndDeletedAtIsNull(
            AppUser.UserRole role
    );
}