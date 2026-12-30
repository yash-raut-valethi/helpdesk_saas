package com.example.helpdesk_saas.dto;


import com.example.helpdesk_saas.models.User;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class OrganizationResponseDTO {

    private String name;

    private String organizationIdentifier;

    private String description;

    private String contactEmail;

    private String contactPhone;

    private String websiteUrl;

    private String logoUrl;

    private String address;

    private String creatorEmail;

    private String admin; // todo actually there are list of admins possible for an org, future implementation will either include list of all admins along with other org agents as org members in clean way Or show only the admin that invited the user

    private String role;

}
