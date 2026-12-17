package com.example.helpdesk_saas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DepartmentRequestDTO {
    @NotBlank
        private String name;
        private String description;
        private String departmentCategory;
}
