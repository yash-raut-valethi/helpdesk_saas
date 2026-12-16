package com.example.helpdesk_saas.dto;

import com.example.helpdesk_saas.enums.InvitationStatus;
import com.example.helpdesk_saas.enums.OrganizationRole;
import lombok.Data;

import java.time.Instant;

@Data
public class OrganizationInvitationDTO {

    private String organizationIdentifier;

    private String invitedByEmail;

    private String invitedToEmail;

    private OrganizationRole role;

    private String token;

    private InvitationStatus status;

    private Instant expiresAt;

    private Instant acceptedAt;

    private String departmentName;


}
