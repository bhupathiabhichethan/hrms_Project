package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "department")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @Column(name = "reference_id")
    private UUID referenceId;

    @PrePersist
    public void generateId() {
        if (referenceId == null) {
            referenceId = UUID.randomUUID();
        }
    }

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "parent_department_id")
    private UUID parentDepartmentId;

    @Column(name = "department_name", nullable = false)
    private String departmentName;

    @Column(name = "department_code")
    private String departmentCode;

    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    @Column(name = "modified_by")
    private UUID modifiedBy;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}