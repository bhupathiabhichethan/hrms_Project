package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.PayrollItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PayrollItemRepository
        extends JpaRepository<PayrollItem, UUID> {

    List<PayrollItem>
    findByPayrollIdAndDeletedAtIsNull(UUID payrollId);
}