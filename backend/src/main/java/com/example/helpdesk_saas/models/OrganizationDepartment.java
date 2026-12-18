package com.example.helpdesk_saas.models;

import com.example.helpdesk_saas.enums.OrganizationDepartmentCategory;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class OrganizationDepartment extends Basemodel {

    @ManyToOne
    private Organization organization;

    private String departmentName;

    private String departmentDescription;

    private OrganizationDepartmentCategory  departmentCategory;

    private boolean isDeleted= false;

}
