package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "position")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "position_title", nullable = false)
    private String positionTitle;

    @Column(name = "position_code", nullable = false, unique = true)
    private String positionCode;

    @Column(name = "reports_to_position_id")
    private UUID reportsToPositionId;

    @Column(name = "headcount")
    private Integer headcount;//Number of employees allowed for that position

    @Column(name = "description")
    private String description;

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