package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.PositionRequestDTO;
import com.hrms.hrms_backend.dto.response.PositionResponseDTO;
import com.hrms.hrms_backend.service.interfaces.PositionServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class PositionController {

    private final PositionServiceInterface positionServiceInterface;

    @PostMapping
    public List<PositionResponseDTO> createPositions(
            @Valid @RequestBody List<PositionRequestDTO> requestDTOs
    ) {

        return positionServiceInterface.createPositions(
                requestDTOs
        );
    }

    @GetMapping("/{positionId}")
    public PositionResponseDTO getPositionById(
            @PathVariable UUID positionId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return positionServiceInterface.getPositionById(
                positionId,
                organizationId,
                branchId
        );
    }

    @GetMapping
    public Page<PositionResponseDTO> getAllPositions(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "")
            String search,

            @RequestParam(defaultValue = "positionTitle")
            String sortBy
    ) {

        return positionServiceInterface.getAllPositions(
                organizationId,
                branchId,
                page,
                size,
                search,
                sortBy
        );
    }

    @PutMapping("/{positionId}")
    public PositionResponseDTO updatePosition(
            @PathVariable UUID positionId,
            @Valid @RequestBody PositionRequestDTO requestDTO
    ) {

        return positionServiceInterface.updatePosition(
                positionId,
                requestDTO
        );
    }

    @DeleteMapping("/{positionId}")
    public String deletePosition(
            @PathVariable UUID positionId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        positionServiceInterface.deletePosition(
                positionId,
                organizationId,
                branchId
        );

        return "Position deleted successfully";
    }
}