
package com.example.helpdesk_saas.models;

import com.example.helpdesk_saas.enums.MembershipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "organizations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_organization_identifier",
                        columnNames = "organization_identifier"
                )
        }
)
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
public class Organization extends Basemodel {

    @ToString.Include
    @Column(nullable = false, length = 100)
    private String name;

    @ToString.Include
    @Column(
            name = "organization_identifier",
            nullable = false,
            length = 50,
            unique = true
    )
    private String organizationIdentifier;

    @Column(length = 1000)
    private String description;

    @Column(length = 255)
    private String contactEmail;

    @Column(length = 30)
    private String contactPhone;

    @Column(length = 255)
    private String websiteUrl;

    @Column(length = 500)
    private String logoUrl;

    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MembershipStatus status = MembershipStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @OneToMany(
            mappedBy = "organization",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrganizationInvitation> invitations =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "organization",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrganizationDepartment> departments =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "organization",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrganizationMembership> memberships =
            new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }

    // Maintain bidirectional membership relationship.
    public void addMembership(OrganizationMembership membership) {

        memberships.add(membership);
        membership.setOrganization(this);
    }

    public void addDepartment(OrganizationDepartment department) {

        departments.add(department);
        department.setOrganization(this);
    }

    public void addInvitation(OrganizationInvitation invitation) {

        invitations.add(invitation);
        invitation.setOrganization(this);
    }
}
