package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/*
reference_id       → unique UUID
organization_id    → org UUID
branch_id          → branch UUID
job_title          → Software Engineer
job_code           → JOB001
job_description    → Develops backend APIs
job_level          → L1 / Junior
deleted_at         → soft delete time
created_at         → created time
created_by         → admin UUID
modified_at        → updated time
modified_by        → updated by UUID
 */
@Entity
@Table(name = "job")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "job_code", nullable = false, unique = true)
    private String jobCode;

    @Column(name = "job_description")
    private String jobDescription;

    @Column(name = "job_level")
    private String jobLevel;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    @Column(name = "modified_by")
    private UUID modifiedBy;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }
}