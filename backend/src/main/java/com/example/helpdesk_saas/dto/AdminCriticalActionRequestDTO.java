package com.example.helpdesk_saas.dto;


import com.example.helpdesk_saas.enums.AdminActionType;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class AdminCriticalActionRequestDTO {
    @Email(message= "User email is invalid")
    private String currentUserEmail;
    private String organizationIdentifier;
    private AdminActionType actionType;
}
