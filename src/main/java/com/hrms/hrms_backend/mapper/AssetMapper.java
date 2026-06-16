package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.AssetAssignmentRequestDTO;
import com.hrms.hrms_backend.dto.request.AssetRequestDTO;
import com.hrms.hrms_backend.dto.response.AssetAssignmentResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetResponseDTO;
import com.hrms.hrms_backend.entity.Asset;
import com.hrms.hrms_backend.entity.AssetAssignment;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestCreateDTO;
import com.hrms.hrms_backend.dto.response.AssetReturnRequestResponseDTO;
import com.hrms.hrms_backend.entity.AssetReturnRequest;

public class AssetMapper {

    private AssetMapper() {
    }

    public static Asset toAssetEntity(AssetRequestDTO dto) {

        return Asset.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .assetCode(dto.getAssetCode())
                .assetName(dto.getAssetName())
                .assetType(dto.getAssetType())
                .serialNumber(dto.getSerialNumber())
                .purchaseDate(dto.getPurchaseDate())
                .purchaseCost(dto.getPurchaseCost())
                .status(dto.getStatus())
                .condition(dto.getCondition())
                .remarks(dto.getRemarks())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static AssetResponseDTO toAssetResponse(Asset asset) {

        return AssetResponseDTO.builder()
                .referenceId(asset.getReferenceId())
                .organizationId(asset.getOrganizationId())
                .branchId(asset.getBranchId())
                .assetCode(asset.getAssetCode())
                .assetName(asset.getAssetName())
                .assetType(asset.getAssetType())
                .serialNumber(asset.getSerialNumber())
                .purchaseDate(asset.getPurchaseDate())
                .purchaseCost(asset.getPurchaseCost())
                .status(asset.getStatus())
                .condition(asset.getCondition())
                .remarks(asset.getRemarks())
                .createdAt(asset.getCreatedAt())
                .modifiedAt(asset.getModifiedAt())
                .createdBy(asset.getCreatedBy())
                .modifiedBy(asset.getModifiedBy())
                .build();
    }

    public static AssetAssignment toAssetAssignmentEntity(
            AssetAssignmentRequestDTO dto
    ) {

        return AssetAssignment.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .assetId(dto.getAssetId())
                .employeeId(dto.getEmployeeId())
                .assignedDate(dto.getAssignedDate())
                .expectedReturnDate(dto.getExpectedReturnDate())
                .assignedCondition(dto.getAssignedCondition())
                .status(Asset.AssetStatus.ASSIGNED)
                .remarks(dto.getRemarks())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static AssetAssignmentResponseDTO toAssetAssignmentResponse(
            AssetAssignment assignment,
            Asset asset,
            Employee employee
    ) {

        return AssetAssignmentResponseDTO.builder()
                .referenceId(assignment.getReferenceId())
                .organizationId(assignment.getOrganizationId())
                .branchId(assignment.getBranchId())
                .assetId(assignment.getAssetId())
                .assetCode(asset != null ? asset.getAssetCode() : null)
                .assetName(asset != null ? asset.getAssetName() : null)
                .assetType(asset != null ? asset.getAssetType() : null)
                .employeeId(assignment.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .assignedDate(assignment.getAssignedDate())
                .expectedReturnDate(assignment.getExpectedReturnDate())
                .actualReturnDate(assignment.getActualReturnDate())
                .assignedCondition(assignment.getAssignedCondition())
                .returnedCondition(assignment.getReturnedCondition())
                .status(assignment.getStatus())
                .remarks(assignment.getRemarks())
                .createdAt(assignment.getCreatedAt())
                .modifiedAt(assignment.getModifiedAt())
                .createdBy(assignment.getCreatedBy())
                .modifiedBy(assignment.getModifiedBy())
                .build();
    }

    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }

    public static AssetReturnRequest toAssetReturnRequestEntity(
            AssetReturnRequestCreateDTO dto
    ) {

        return AssetReturnRequest.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .assetId(dto.getAssetId())
                .assignmentId(dto.getAssignmentId())
                .employeeId(dto.getEmployeeId())
                .reason(dto.getReason())
                .requestedReturnDate(dto.getRequestedReturnDate())
//                .createdBy(dto.getCreatedBy())
                .build();
    }
    public static AssetReturnRequestResponseDTO
    toAssetReturnRequestResponse(
            AssetReturnRequest request,
            Asset asset,
            Employee employee
    ) {

        return AssetReturnRequestResponseDTO.builder()

                .referenceId(request.getReferenceId())

                .organizationId(request.getOrganizationId())

                .branchId(request.getBranchId())

                .assetId(request.getAssetId())

                .assetCode(
                        asset != null
                                ? asset.getAssetCode()
                                : null
                )

                .assetName(
                        asset != null
                                ? asset.getAssetName()
                                : null
                )

                .assignmentId(request.getAssignmentId())

                .employeeId(request.getEmployeeId())

                .employeeName(
                        employee != null
                                ? getFullName(employee)
                                : null
                )

                .employeeCode(
                        employee != null
                                ? employee.getEmployeeCode()
                                : null
                )

                .reason(request.getReason())

                .requestedReturnDate(
                        request.getRequestedReturnDate()
                )

                .status(request.getStatus())

                .hrRemarks(request.getHrRemarks())

                .createdAt(request.getCreatedAt())

                .modifiedAt(request.getModifiedAt())


                .createdBy(request.getCreatedBy())
                .modifiedBy(request.getModifiedBy())

                .build();
    }
}