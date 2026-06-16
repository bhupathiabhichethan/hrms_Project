package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "clock_in")
    private LocalDateTime clockIn;

    @Column(name = "clock_out")
    private LocalDateTime clockOut;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "source", columnDefinition = "attendance_source_type")
    private AttendanceSourceType source;

    @Column(name = "working_hours")
    private BigDecimal workingHours;

    @Column(name = "overtime_hours")
    private BigDecimal overtimeHours;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "attendance_status_type")
    private AttendanceStatusType status;

    @Column(name = "regularized")
    private Boolean regularized;


    @Column(name = "late_mark")
    private Boolean lateMark;

    @Column(name = "early_logout")
    private Boolean earlyLogout;

    @Column(name = "remarks")
    private String remarks;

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

        if (status == null) {
            status = AttendanceStatusType.ABSENT;
        }

        if (workingHours == null) {
            workingHours = BigDecimal.ZERO;
        }

        if (overtimeHours == null) {
            overtimeHours = BigDecimal.ZERO;
        }

        if (regularized == null) {
            regularized = false;
        }

        if (lateMark == null) {
            lateMark = false;
        }

        if (earlyLogout == null) {
            earlyLogout = false;
        }
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum AttendanceSourceType {
        WEB,
        MOBILE,
        BIOMETRIC,
        MANUAL
    }
    public enum AttendanceStatusType {

        IN_PROGRESS,

        PRESENT,

        ABSENT,

        HALF_DAY,

        WEEKEND,

        HOLIDAY,

        WEEKEND_WORKED,

        HOLIDAY_WORKED,

        ON_LEAVE
    }
}