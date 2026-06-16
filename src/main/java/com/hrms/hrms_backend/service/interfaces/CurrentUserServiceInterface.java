package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.entity.AppUser;

import java.util.UUID;

public interface CurrentUserServiceInterface {

    AppUser getCurrentUser();

    UUID getCurrentUserId();

    UUID getCurrentEmployeeId();

    UUID getCurrentOrganizationId();

    UUID getCurrentBranchId();

    AppUser.UserRole getCurrentRole();

    boolean hasRole(AppUser.UserRole role);
}