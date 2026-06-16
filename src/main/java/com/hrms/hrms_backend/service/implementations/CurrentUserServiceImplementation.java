package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.entity.AppUser;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CurrentUserServiceImplementation implements CurrentUserServiceInterface {

    @Override
    public AppUser getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new InvalidRequestException("No authenticated user found");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof AppUser appUser)) {
            throw new InvalidRequestException("Invalid authenticated user");
        }

        return appUser;
    }

    @Override
    public UUID getCurrentUserId() {
        return getCurrentUser().getReferenceId();
    }

    @Override
    public UUID getCurrentEmployeeId() {

        UUID employeeId = getCurrentUser().getEmployeeId();

        if (employeeId == null) {
            throw new InvalidRequestException("Current user is not linked with any employee");
        }

        return employeeId;
    }

    @Override
    public UUID getCurrentOrganizationId() {
        return getCurrentUser().getOrganizationId();
    }

    @Override
    public UUID getCurrentBranchId() {
        return getCurrentUser().getBranchId();
    }

    @Override
    public AppUser.UserRole getCurrentRole() {
        return getCurrentUser().getRole();
    }

    @Override
    public boolean hasRole(AppUser.UserRole role) {
        return getCurrentRole() == role;
    }
}
//We created till this file on 16-05-2026