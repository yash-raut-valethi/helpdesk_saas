
package com.example.helpdesk_saas.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
name = "users",
uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_users_email",
                columnNames = "email"
        )
}
)
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
public class User extends Basemodel {

    @ToString.Include
    @Column(nullable = false, length = 255)
    private String name;

    @ToString.Include
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private String password;

    @OneToMany(
            mappedBy = "member",
            fetch = FetchType.LAZY
    )
    private List<OrganizationMembership> memberships =
            new ArrayList<>();

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

}
