package com.example.helpdesk_saas.controller;


import com.example.helpdesk_saas.dto.*;
import com.example.helpdesk_saas.service.OrganizationService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/organization")
public class OrganizationController {
    private final OrganizationService organizationService;
    @Value("${jwt.admin-token-expiration-ms}")
    private long adminTokenExpiration;


    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping("/create")
    public ResponseEntity<OrganizationResponseDTO> createOrganization(@Valid @RequestBody OrganizationRequestDTO requestDTO){
        OrganizationResponseDTO responseDTO = organizationService.createOrganization(requestDTO.getName(), requestDTO.getOrganizationIdentifier(), requestDTO.getDescription(), requestDTO.getContactEmail(), requestDTO.getContactPhone(), requestDTO.getWebsiteUrl(), requestDTO.getAddress(), requestDTO.getLogoUrl(), requestDTO.getDepartments());
        return ResponseEntity.ok(responseDTO);
    }


    @GetMapping("/fetch/all")
    public ResponseEntity<List<OrganizationResponseDTO>> getAllOrganizations(){
        List<OrganizationResponseDTO> responseDTOs = organizationService.getOrganizations();
        return ResponseEntity.ok(responseDTOs);
    }


    @PostMapping("/verify/action")
    public ResponseEntity<String> verifyAdminCriticalAction(@Valid @RequestBody AdminCriticalActionRequestDTO requestDTO, HttpServletResponse servletResponse){
        AdminCriticalActionResponseDTO response = organizationService.verifyAdmin(requestDTO.getCurrentUserEmail(), requestDTO.getOrganizationIdentifier(), requestDTO.getActionType());
        ResponseCookie adminInitialAccessCookie = ResponseCookie.from("adminInitialAccessToken", response.getFirstAdminToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofMillis(adminTokenExpiration))
                .sameSite("Lax")
                .build();

        servletResponse.addHeader(HttpHeaders.SET_COOKIE, adminInitialAccessCookie.toString());
        return ResponseEntity.ok(response.getMessage());
    }



    @PostMapping("/verify/action/validate")
    public ResponseEntity<String> validateOtpForAdminCriticalAction(@Valid @RequestBody AdminCriticalActionValidateRequestDTO requestDTO, @CookieValue(name = "adminInitialAccessToken", required = false) String adminInitialAccessToken, HttpServletResponse servletResponse){
        if(adminInitialAccessToken == null || adminInitialAccessToken.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AdminCriticalActionFinalResponseDTO response = organizationService.validateOTPAndGenerateFinalAdminAccessToken(adminInitialAccessToken, requestDTO.getOtp());

        ResponseCookie adminFinalAccessCookie = ResponseCookie.from("adminFinalAccessToken", response.getFinalAdminAccessToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofMillis(adminTokenExpiration))
                .sameSite("Lax")
                .build();
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, adminFinalAccessCookie.toString());
        return ResponseEntity.ok("OTP validated! Please continue with the intended action.");
    }

    @PatchMapping("/update")
    public ResponseEntity<OrganizationResponseDTO> editOrganizationDetails(@Valid @RequestBody OrganizationUpdateRequestDTO requestDTO){
        OrganizationResponseDTO responseDTO = organizationService.editOrganizationDetails(requestDTO.getName(), requestDTO.getOrganizationIdentifier(),  requestDTO.getDescription(), requestDTO.getContactEmail(), requestDTO.getContactPhone(), requestDTO.getWebsiteUrl(), requestDTO.getLogoUrl(), requestDTO.getAddress());
        return ResponseEntity.ok(responseDTO);
    }


    @PostMapping("/add/agent")
    public ResponseEntity<InviteResponseDTO> addAgentToOrganization(@Valid @RequestBody MemberRequestDTO requestDTO, @CookieValue(name = "adminFinalAccessToken", required = false) String adminFinalAccessToken){
        if(adminFinalAccessToken == null || adminFinalAccessToken.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        InviteResponseDTO responseDTO= organizationService.inviteAgentToOrganization(adminFinalAccessToken, requestDTO.getEmail().trim(), requestDTO.getDepartment().trim());
        return ResponseEntity.ok(responseDTO);

    }

    @PostMapping("/block/member")
    public ResponseEntity<InviteResponseDTO> blockAgentFromOrganization(@Valid @RequestBody MemberRequestDTO requestDTO, @CookieValue(name = "adminFinalAccessToken", required = false) String adminFinalAccessToken){
        if(adminFinalAccessToken == null || adminFinalAccessToken.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return null;//todo: Complete API
    }

    @PostMapping("/assign/admin")
    public ResponseEntity<InviteResponseDTO> assignNewAdminForOrganization(@Valid @RequestBody MemberRequestDTO requestDTO, @CookieValue(name = "adminFinalAccessToken", required = false) String adminFinalAccessToken){
        if(adminFinalAccessToken == null || adminFinalAccessToken.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        InviteResponseDTO responseDTO = organizationService.inviteNewAdminToOrganization(adminFinalAccessToken, requestDTO.getEmail());
        return ResponseEntity.ok(responseDTO);}



    @DeleteMapping("/deActivate-organization")
    public ResponseEntity<DeletedOrganizationResponseDTO> deActivateOrganization(@Valid @RequestBody OrganizationRequestDTO requestDTO, @CookieValue(name = "adminFinalAccessToken", required = false) String adminFinalAccessToken){
        if (adminFinalAccessToken == null || adminFinalAccessToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        DeletedOrganizationResponseDTO responseDTO = organizationService.deActivateOrganization(adminFinalAccessToken , requestDTO.getOrganizationIdentifier());
        return ResponseEntity.ok(responseDTO);
    }





//
//    @PostMapping("/transfer/admin/request")
//    public ResponseEntity<String> addNewAdmin( @Valid @RequestBody AdminTransferRequestDTO requestDTO){
//        String response = organizationService.addNewAdmin(requestDTO.getCurrentUserEmail(), requestDTO.getSlug());
//        return ResponseEntity.ok(response);
//    }
//
//    @PostMapping("/remove/self/admin")
//    public ResponseEntity<Void> removeSelfAdminAccess(){
//        String response = organizationService.removeSelfAdminAccess();
//    }
//
//    @PostMapping("/transfer/admin/request/validate")
//    public ResponseEntity<Void> transferAdminRequestValidate(@Valid @RequestBody AdminTransferRequestValidateDTO requestDTO){
//        String response = organizationService.verifyAdminTransferRequestValidate(requestDTO.getCurrentUserEmail(), requestDTO.getOtp());
//        return ResponseEntity.ok(response);
//    }
//
//
//    @PostMapping
//    public ResponseEntity<Void>
//



}
