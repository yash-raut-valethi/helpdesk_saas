
package com.example.helpdesk_saas.models;

import com.example.helpdesk_saas.enums.OrganizationRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
name = "organization_memberships",
indexes = {
        @Index(
                name = "idx_membership_user",
                columnList = "user_id"
        ),
        @Index(
                name = "idx_membership_organization",
                columnList = "organization_id"
        )
}
)
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
public class OrganizationMembership extends Basemodel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrganizationRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private OrganizationDepartment department;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

}
