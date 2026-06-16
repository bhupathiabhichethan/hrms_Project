package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.response.OfferLetterResponseDTO;
import com.hrms.hrms_backend.service.interfaces.RecruitmentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/public/offers")
@RequiredArgsConstructor
public class PublicOfferController {

    private final RecruitmentServiceInterface recruitmentServiceInterface;

    @GetMapping("/{offerLetterId}/accept")
    public String acceptOfferLetter(
            @PathVariable UUID offerLetterId
    ) {

        recruitmentServiceInterface.acceptOfferLetter(
                offerLetterId
        );

        return "Offer accepted successfully";
    }

    @GetMapping("/{offerLetterId}/decline")
    public String declineOfferLetter(
            @PathVariable UUID offerLetterId
    ) {

        recruitmentServiceInterface.declineOfferLetter(
                offerLetterId
        );

        return "Offer declined successfully";
    }
}