package com.example.helpdesk_saas.dto;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InviteResponseDTO
{
    private String inviteCode;
    private String inviteeEmail;
    private LocalDateTime invitedAt;
    private String inviteeName;
    private String inviteePhone;
    private String inviteStatus;
    private LocalDateTime inviteAcceptedOrRejectedAt;
    private String organizationName;
    private String organizationIdentifier;
    private String organizationRole;
    private String department = "Not Applicable";
}
