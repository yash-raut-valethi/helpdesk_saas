package com.example.helpdesk_saas.util;

import com.example.helpdesk_saas.dto.InviteResponseDTO;
import com.example.helpdesk_saas.dto.OrganizationInvitationDTO;
import com.example.helpdesk_saas.dto.OrganizationResponseDTO;
import com.example.helpdesk_saas.models.Organization;
import com.example.helpdesk_saas.models.OrganizationInvitation;

public class EntityDTOMapper {

    public static OrganizationResponseDTO toOrganizationResponseDTO(Organization organization){

        OrganizationResponseDTO responseDTO = new OrganizationResponseDTO();

        responseDTO.setName(organization.getName());
        responseDTO.setOrganizationIdentifier(organization.getOrganizationIdentifier());
        responseDTO.setDescription(organization.getDescription());
        responseDTO.setContactEmail(organization.getContactEmail());
        responseDTO.setContactPhone(organization.getContactPhone());
        responseDTO.setWebsiteUrl(organization.getWebsiteUrl());
        responseDTO.setAddress(organization.getAddress());
        responseDTO.setLogoUrl(organization.getLogoUrl());
        responseDTO.setCreatorEmail(organization.getCreatedBy().getEmail());

        return responseDTO;
    }

    public static OrganizationInvitationDTO toOrganizationInvitationDTO(OrganizationInvitation invitation){
        OrganizationInvitationDTO responseDTO = new OrganizationInvitationDTO();
        responseDTO.setInvitedByEmail(invitation.getInvitedBy().getEmail());
        responseDTO.setInvitedToEmail(invitation.getInvitedUser().getEmail());
        responseDTO.setDepartmentName(invitation.getDepartment().getDepartmentName());




        return responseDTO;
    }

    public static InviteResponseDTO toInviteResponseDTO(OrganizationInvitation invitation){
        InviteResponseDTO responseDTO = new InviteResponseDTO();
        responseDTO.setInviteCode(invitation.getInviteCode());
        responseDTO.setInviteAcceptedOrRejectedAt(invitation.getAcceptedOrRejectedAt());
        responseDTO.setOrganizationRole(invitation.getRole().toString());
        responseDTO.setOrganizationIdentifier(invitation.getOrganization().getOrganizationIdentifier());
        responseDTO.setOrganizationName(invitation.getOrganization().getName());
        responseDTO.setInviteStatus(invitation.getStatus().toString());
        responseDTO.setInvitedAt(invitation.getInvitedAt());
        responseDTO.setInviteeName(invitation.getInvitedBy().getName());
        responseDTO.setInviteeEmail(invitation.getInvitedUser().getEmail());
        responseDTO.setDepartment(invitation.getDepartment().getDepartmentName());
        responseDTO.setDepartmentCategory(invitation.getDepartment().getDepartmentCategory().toString());
        return responseDTO;
    }
}
