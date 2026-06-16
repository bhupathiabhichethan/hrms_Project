package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HolidayCalendarRepository
        extends JpaRepository<HolidayCalendar, UUID> {

    boolean existsByBranchIdAndHolidayDateAndDeletedAtIsNull(
            UUID branchId,
            LocalDate holidayDate
    );

    boolean existsByHolidayDateAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            LocalDate holidayDate,
            UUID organizationId,
            UUID branchId
    );

    Optional<HolidayCalendar>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<HolidayCalendar>
    findByHolidayDateAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            LocalDate holidayDate,
            UUID organizationId,
            UUID branchId
    );

    List<HolidayCalendar>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}