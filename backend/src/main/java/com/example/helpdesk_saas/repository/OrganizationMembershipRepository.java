package com.example.helpdesk_saas.repository;

import com.example.helpdesk_saas.enums.OrganizationRole;
import com.example.helpdesk_saas.models.Organization;
import com.example.helpdesk_saas.models.OrganizationMembership;
import com.example.helpdesk_saas.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OrganizationMembershipRepository extends JpaRepository<OrganizationMembership,Long>
{
//    Optional<OrganizationMembership> findByOrganizationAndMemberAndRoleAndIsDeletedFalse(Organization organization, User newAdmin, OrganizationRole role);


    Optional<OrganizationMembership> findByOrganization_OrganizationIdentifierAndMemberAndRoleAndIsDeletedFalse(String organizationIdentifier, User member, OrganizationRole role);
}
