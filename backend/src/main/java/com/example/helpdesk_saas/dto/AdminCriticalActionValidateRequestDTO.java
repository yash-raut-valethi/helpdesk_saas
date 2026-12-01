package com.example.helpdesk_saas.dto;


import lombok.Data;

@Data
public class AdminCriticalActionValidateRequestDTO {
    private String otp;
    private String currentUserEmail;
}
