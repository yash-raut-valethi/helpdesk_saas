package com.example.helpdesk_saas.util;

import com.example.helpdesk_saas.dto.OrganizationInvitationDTO;
import com.example.helpdesk_saas.dto.OrganizationResponseDTO;
import com.example.helpdesk_saas.models.Organization;
import com.example.helpdesk_saas.models.OrganizationInvitation;

public class EntityDTOMapper {

    public static OrganizationResponseDTO toOrganizationResponseDTO(Organization organization){

        OrganizationResponseDTO responseDTO = new OrganizationResponseDTO();

        responseDTO.setName(organization.getName());
        responseDTO.setSlug(organization.getSlug());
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
}
