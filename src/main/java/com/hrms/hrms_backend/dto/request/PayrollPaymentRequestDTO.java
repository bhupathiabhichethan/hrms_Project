package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollPaymentRequestDTO {

    private String bankReferenceNo;

    private UUID modifiedBy;
}