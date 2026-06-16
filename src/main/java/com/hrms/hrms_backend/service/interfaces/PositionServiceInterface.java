package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.PositionRequestDTO;
import com.hrms.hrms_backend.dto.response.PositionResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface PositionServiceInterface {

    List<PositionResponseDTO> createPositions(
            List<PositionRequestDTO> requestDTOs
    );

    PositionResponseDTO getPositionById(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    );

    Page<PositionResponseDTO> getAllPositions(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy
    );

    PositionResponseDTO updatePosition(
            UUID positionId,
            PositionRequestDTO requestDTO
    );

    void deletePosition(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    );
}