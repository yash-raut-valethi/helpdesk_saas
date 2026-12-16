package com.example.helpdesk_saas.models;


import jakarta.persistence.Entity;
import lombok.Data;

@Entity
@Data
public class OrganizationAgent extends User{
    private Organization organization;
    private OrganizationDepartment organizationDepartment;
    private OrganizationInvitation invitation;
}
