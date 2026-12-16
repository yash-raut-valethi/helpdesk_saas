package com.example.helpdesk_saas.repository;

import com.example.helpdesk_saas.models.OrganizationInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitation, String> {

    Boolean existsByInviteCode(String inviteCode);
}
