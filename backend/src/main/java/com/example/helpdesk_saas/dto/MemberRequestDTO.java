package com.example.helpdesk_saas.dto;

import lombok.Data;

@Data
public class MemberRequestDTO {
    private String email;
    private String organizationIdentifier;
    private String organizationRole;
    private String department;
}
