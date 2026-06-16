package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "weekend_policy")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeekendPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "policy_name", nullable = false)
    private String policyName;

    @Column(name = "monday_off")
    private Boolean mondayOff;

    @Column(name = "tuesday_off")
    private Boolean tuesdayOff;

    @Column(name = "wednesday_off")
    private Boolean wednesdayOff;

    @Column(name = "thursday_off")
    private Boolean thursdayOff;

    @Column(name = "friday_off")
    private Boolean fridayOff;

    @Column(name = "saturday_off")
    private Boolean saturdayOff;

    @Column(name = "sunday_off")
    private Boolean sundayOff;

    @Column(name = "active")
    private Boolean active;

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
        if (createdAt == null) createdAt = LocalDateTime.now();

        if (mondayOff == null) mondayOff = false;
        if (tuesdayOff == null) tuesdayOff = false;
        if (wednesdayOff == null) wednesdayOff = false;
        if (thursdayOff == null) thursdayOff = false;
        if (fridayOff == null) fridayOff = false;
        if (saturdayOff == null) saturdayOff = true;
        if (sundayOff == null) sundayOff = true;

        if (active == null) active = true;
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }
}