package com.example.helpdesk_saas.repository;

import com.example.helpdesk_saas.models.Organization;
import com.example.helpdesk_saas.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.JpqlQueryBuilder;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository  extends JpaRepository<Organization, Long> {

    Optional<Organization> findByNameAndIsDeletedFalse(String name);

    Optional<Organization> findByOrganizationIdentifierAndAdmin(String organizationIdentifier, User admin);

    Optional<Organization> findByOrganizationIdentifierAndAdminAndIsDeletedFalse(String organizationIdentifier, User admin);

    Optional<Organization> findByOrganizationIdentifierAndIsDeletedFalse(String organizationIdentifier);

    List<Organization> findByMemberships_Member_EmailAndIsDeletedFalseAndMemberships_IsDeletedFalse(
            String email
    );

}
