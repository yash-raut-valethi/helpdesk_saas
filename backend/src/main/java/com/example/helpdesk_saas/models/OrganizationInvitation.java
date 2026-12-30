package com.example.helpdesk_saas.models;


import com.example.helpdesk_saas.enums.InvitationStatus;
import com.example.helpdesk_saas.enums.AdminActionType;
import com.example.helpdesk_saas.enums.OrganizationRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "organization_invitations")
@Getter
@Setter
public class OrganizationInvitation extends Basemodel {

    private String inviteCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    private Instant invitedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_by", nullable = false)
    private User invitedBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_user", nullable = false)
    private User invitedUser;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganizationRole role;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminActionType type;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private OrganizationDepartment department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant acceptedOrRejectedAt;

    private boolean isDeleted = false;
}

