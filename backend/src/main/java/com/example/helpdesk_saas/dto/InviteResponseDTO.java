package com.example.helpdesk_saas.dto;


import lombok.Data;

import java.time.Instant;

@Data
public class InviteResponseDTO
{
    private String inviteCode;
    private String inviteeEmail;
    private Instant invitedAt;
    private String inviteeName;
    private String inviteStatus;
    private Instant inviteAcceptedOrRejectedAt;
    private String organizationName;
    private String organizationIdentifier;
    private String organizationRole;
    private String department = "Not Applicable";
    private String departmentCategory = "Not Applicable";
}
