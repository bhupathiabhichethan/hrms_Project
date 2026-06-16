package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.OfferLetter;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferStatusUpdateRequestDTO {

    private OfferLetter.OfferStatus status;

//    private UUID modifiedBy;
}