package com.example.helpdesk_saas.repository;

import com.example.helpdesk_saas.models.OrganizationDepartment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationDepartmentRepository extends JpaRepository<OrganizationDepartment,Long> {


    Optional<OrganizationDepartment> findByDepartmentNameAndIsDeletedFalse(String departmentName);


}
