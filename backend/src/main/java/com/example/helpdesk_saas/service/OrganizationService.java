package com.example.helpdesk_saas.service;

import com.example.helpdesk_saas.dto.*;
import com.example.helpdesk_saas.enums.AdminActionType;
import com.example.helpdesk_saas.enums.InvitationStatus;
import com.example.helpdesk_saas.enums.OrganizationDepartmentCategory;
import com.example.helpdesk_saas.enums.OrganizationRole;
import com.example.helpdesk_saas.exception.*;
import com.example.helpdesk_saas.models.*;
import com.example.helpdesk_saas.repository.*;
import com.example.helpdesk_saas.util.EmailUtil;
import com.example.helpdesk_saas.util.EntityDTOMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.security.InvalidParameterException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.example.helpdesk_saas.util.AuthUtil.getCurrentUserFromSession;



@Service
public class OrganizationService {


    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final OrganizationMembershipRepository organizationMembershipRepository;
    private final OrganizationInvitationRepository organizationInvitationRepository;
    private final OrganizationDepartmentRepository organizationDepartmentRepository;
    private final MailService mailService;
    private final RedisTemplate<String,String> redisTemplate;
    @Value("${JWT_SECRET}")
    private String jwtSecret;
    private static final String CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final SecureRandom RANDOM = new SecureRandom();



    public OrganizationService(OrganizationRepository organizationRepository, UserRepository userRepository, OrganizationInvitationRepository organizationInvitationRepository, OrganizationMembershipRepository organizationMembershipRepository, OrganizationDepartmentRepository organizationDepartmentRepository, MailService mailService, RedisTemplate<String,String> redisTemplate) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.organizationMembershipRepository = organizationMembershipRepository;
        this.organizationDepartmentRepository = organizationDepartmentRepository;
        this.mailService = mailService;
        this.redisTemplate = redisTemplate;
        this.organizationInvitationRepository = organizationInvitationRepository;
    }

    @Transactional
    public OrganizationResponseDTO createOrganization(String name, String organizationIdentifier, String description, String contactEmail, String contactPhone, String websiteUrl, String address, String logoUrl, List<DepartmentRequestDTO> departmentDTOs) {
        User currentUser = getCurrentUserFromSession();
        User creator = userRepository.findByEmailAndIsDeletedFalse(currentUser.getEmail()).orElseThrow(() -> new UserNotFoundException("User not found in database. Please register again."));
        if (organizationRepository.findByNameAndIsDeletedFalse(name).isPresent()) {
            throw new OrganizationAlreadyExistException("Organization with this name already exists");
        }
        if (organizationRepository.findByOrganizationIdentifierAndIsDeletedFalse(organizationIdentifier).isPresent()) {
            throw new OrganizationAlreadyExistException("Organization with this identifier already exists");
        }

        Organization organization = new Organization();

        organization.setName(name);
        organization.setOrganizationIdentifier(organizationIdentifier);
        organization.setDescription(description);
        organization.setContactEmail(contactEmail);
        organization.setContactPhone(contactPhone);
        organization.setWebsiteUrl(websiteUrl);
        organization.setAddress(address);
        organization.setLogoUrl(logoUrl);
        organization.setCreatedBy(creator);
        organization.getAdmins().add(creator);
        organization.setDeleted(false);
        // creating Organization membership for the creator user
        OrganizationMembership organizationMembership = new OrganizationMembership();
        organizationMembership.setMember(creator);
        organizationMembership.setOrganization(organization);
        organizationMembership.setRole(OrganizationRole.ADMIN);
        organization.getMemberships().add(organizationMembership);


        //creating and saving departments for the organization
        List<OrganizationDepartment>  organizationDepartments = new ArrayList<>();
        for (DepartmentRequestDTO departmentDTO : departmentDTOs) {
            OrganizationDepartment organizationDepartment = new OrganizationDepartment();
            organizationDepartment.setOrganization(organization);
            organizationDepartment.setDepartmentName(departmentDTO.getName());
            organizationDepartment.setDepartmentDescription(departmentDTO.getDescription());
            organizationDepartment.setDepartmentCategory(OrganizationDepartmentCategory.valueOf(departmentDTO.getDepartmentCategory()));
            organizationDepartments.add(organizationDepartment);
        }
        organization.setDepartments(organizationDepartments);
        organizationRepository.save(organization);
        organizationMembershipRepository.save(organizationMembership);


        return EntityDTOMapper.toOrganizationResponseDTO(organization);
    }


    @Transactional //todo future update should ask for admin otp verification for this api
    public OrganizationResponseDTO editOrganizationDetails(String name, String slug,  String description, String contactEmail, String contactPhone, String websiteUrl, String address, String logoUrl){
        User currentUser = getCurrentUserFromSession();
        Organization organization = organizationRepository.findByOrganizationIdentifierAndAdminsAndIsDeletedFalse(slug, currentUser).orElseThrow(() -> new OrganizationNotFoundException("Organization not found Or User is not authorized to perform this action"));

        if(name!=null && !name.isBlank() && !name.trim().equals(organization.getName())  && organizationRepository.findByNameAndIsDeletedFalse(name.trim()).isPresent()){
            throw new OrganizationAlreadyExistException("Organization with this name already exists");
        }

        if(name!=null && !name.isBlank())
        {organization.setName(name);}
        if(description!=null && !description.isBlank())
        {organization.setDescription(description);}
        if(contactEmail!=null && !contactEmail.isBlank())
        {organization.setContactEmail(contactEmail);}
        if(contactPhone!=null && !contactPhone.isBlank())
        {organization.setContactPhone(contactPhone);}
        if(websiteUrl!=null && !websiteUrl.isBlank())
        {organization.setWebsiteUrl(websiteUrl);}
        if(address!=null && !address.isBlank())
        {organization.setAddress(address);}
        if(logoUrl!=null && !logoUrl.isBlank())
        {organization.setLogoUrl(logoUrl);}

        organizationRepository.save(organization);
        return EntityDTOMapper.toOrganizationResponseDTO(organization);
    }



@Transactional
public AdminCriticalActionResponseDTO verifyAdmin(String currentUserEmail, String organizationSlug, AdminActionType actionType) {
    User currentUser = getCurrentUserFromSession();
    if (!currentUser.getEmail().equals(currentUserEmail)) {
        throw new InvalidCredentialsException("User is not authorized to perform this action");
    }
    Organization organization = organizationRepository.findByOrganizationIdentifierAndAdminsAndIsDeletedFalse(organizationSlug, currentUser).orElseThrow(() -> new OrganizationNotFoundException("Organization not found Or User is not authorized to perform this action"));

    // sending an otp email for verification of the current admin's email id (via dedicated util method)
    String subject = "OTP to verify Admin Action";
    String body = "Hello " + organization.getName()+ " Admin ! ,\n\n";
    sendEmailOtpForVerification(currentUser.getEmail(), subject, body);
    AdminCriticalActionResponseDTO responseDTO = new AdminCriticalActionResponseDTO();
    responseDTO.setMessage("Please check the OTP sent to the registered email ID");
    responseDTO.setFirstAdminToken(generateInitialAdminAccessToken(currentUserEmail, organizationSlug, actionType));
    return responseDTO ;

    }




    public String generateInitialAdminAccessToken(String currentUserEmail, String organizationIdentifier, AdminActionType actionType){
        Instant now = Instant.now();
        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );

        return Jwts.builder()
                .subject(currentUserEmail)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(5, ChronoUnit.MINUTES)))

                .claim("email", currentUserEmail)
                .claim("organizationIdentifier", organizationIdentifier)
                .claim("actionType", actionType.name())
                .claim("verificationStatus", "UNVERIFIED")
                .claim("purpose", "INITIAL_ADMIN_VERIFICATION")

                .signWith(key)
                .compact();
    }



    public AdminCriticalActionFinalResponseDTO validateOTPAndGenerateFinalAdminAccessToken(String adminInitialAccessToken, String otp) {
        User currentUser = getCurrentUserFromSession();
        if(otp == null || otp.isBlank()){
            throw new InvalidCredentialsException("OTP is required");
        }

        if(!verifyInitialAdminAccessToken(adminInitialAccessToken, currentUser.getEmail())){
            throw new UnAuthorizedAccessException("User unauthorized to perform this action");
        }


        if(!Objects.equals(redisTemplate.opsForValue().get(currentUser.getEmail()), otp)){
            throw new InvalidCredentialsException("OTP does not match");
        }
        redisTemplate.delete(currentUser.getEmail());
        AdminCriticalActionFinalResponseDTO responseDTO = new AdminCriticalActionFinalResponseDTO();
        responseDTO.setMessage("OTP Verified!");
        responseDTO.setFinalAdminAccessToken(generateFinalAdminAccessToken(currentUser.getEmail(), adminInitialAccessToken));
        return responseDTO ;


    }

    // helper method
    public String generateFinalAdminAccessToken(String currentUserEmail, String adminInitialAccessToken) {
        Instant now = Instant.now();
        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );

        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(adminInitialAccessToken)
                .getPayload();

        return Jwts.builder()
                .subject(currentUserEmail)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(5, ChronoUnit.MINUTES)))

                .claim("email", currentUserEmail)
                .claim("organizationIdentifier", claims.get("organizationIdentifier",String.class))
                .claim("actionType", claims.get("actionType",String.class))
                .claim("verificationStatus", "VERIFIED")
                .claim("purpose", "FINAL_ADMIN_VERIFICATION")
                .signWith(key)
                .compact();
    }



    @Transactional
    public InviteResponseDTO inviteAgentToOrganization(String finalAdminAccessToken, String memberEmail, String departmentName){
        User currentUser = getCurrentUserFromSession();
        Claims claims = verifyFinalAdminAccessToken(finalAdminAccessToken, currentUser.getEmail());
        if(!organizationMembershipRepository.findByOrganization_OrganizationIdentifierAndMemberAndRoleAndIsDeletedFalse(claims.get("organizationIdentifier",String.class), currentUser, OrganizationRole.ADMIN).isPresent()){
            throw new UnAuthorizedAccessException("User unauthorized to perform this action");
        }
        if(!claims.get("actionType",String.class).equals("ADD_ORG_AGENT")){
            throw new IllegalStateException("Invalid action type detected");
        }


        String organizationIdentifier = claims.get("organizationIdentifier",String.class);
        Organization organization= organizationRepository.findByOrganizationIdentifierAndIsDeletedFalse(organizationIdentifier).orElseThrow(()->new InvalidParameterException("Given Organization does not exist"));
        User newAgent = userRepository.findByEmailAndIsDeletedFalse(memberEmail)
                .orElseThrow(() ->
                        new UserNotFoundException("Invalid or unregistered email id entered."));
        // creating invitation for the new agent
        String invitationCode = generateInvitationCode();
        OrganizationInvitation newAgentInvitation = new OrganizationInvitation();
        newAgentInvitation.setOrganization(organization);
        newAgentInvitation.setInviteCode(invitationCode);
        newAgentInvitation.setInvitedBy(currentUser);
        newAgentInvitation.setStatus(InvitationStatus.ACTIVE);
        newAgentInvitation.setInvitedAt(Instant.now());
        newAgentInvitation.setInvitedUser(newAgent);
        newAgentInvitation.setExpiresAt(Instant.now().plus(48, ChronoUnit.HOURS));
        newAgentInvitation.setRole(OrganizationRole.AGENT);
        OrganizationDepartment newAgentDepartment = organizationDepartmentRepository.findByDepartmentNameAndIsDeletedFalse(departmentName).orElseThrow(() -> new InvalidParameterException("Invalid department name entered."));
        newAgentInvitation.setDepartment(newAgentDepartment);
        organizationInvitationRepository.save(newAgentInvitation);
        return EntityDTOMapper.toInviteResponseDTO(newAgentInvitation);



    }


    @Transactional
    public InviteResponseDTO inviteNewAdminToOrganization(String finalAdminAccessToken, String newAdminEmail){
        User currentUser = getCurrentUserFromSession();
        Claims claims = verifyFinalAdminAccessToken(finalAdminAccessToken, currentUser.getEmail());
        //checking current user is an admin of organization
        if(!organizationMembershipRepository.findByOrganization_OrganizationIdentifierAndMemberAndRoleAndIsDeletedFalse(claims.get("organizationIdentifier",String.class), currentUser, OrganizationRole.ADMIN).isPresent()){
            throw new UnAuthorizedAccessException("User unauthorized to perform this action");
        }
        if(!claims.get("actionType",String.class).equals("ASSIGN_ORG_ADMIN")){
            throw new IllegalStateException("Invalid action type detected");
        }

        String organizationIdentifier = claims.get("organizationIdentifier",String.class);
        User newAdmin = userRepository.findByEmailAndIsDeletedFalse(newAdminEmail)
            .orElseThrow(() ->
                    new UserNotFoundException("Invalid or unregistered email id entered."));
        Organization organization = organizationRepository.findByOrganizationIdentifierAndIsDeletedFalse(organizationIdentifier).orElseThrow(() -> new InvalidParameterException("Invalid organization identifier"));
        if (newAdmin.getId().equals(currentUser.getId()) || organizationMembershipRepository.findByOrganization_OrganizationIdentifierAndMemberAndRoleAndIsDeletedFalse(organizationIdentifier, newAdmin, OrganizationRole.ADMIN).isPresent()) {
        throw new IllegalArgumentException("Given account is already an admin of the organization");
        }

        List<OrganizationMembership> memberships = organization.getMemberships();

        OrganizationMembership currentAdminMembership = memberships.stream()
                .filter(m -> !m.isDeleted()
                        && m.getMember().getId().equals(currentUser.getId())
                        && m.getRole() == OrganizationRole.ADMIN)
                .findFirst()
                .orElseThrow(() ->
                        new OrganizationMemberNotFound("Current admin membership not found"));

        OrganizationMembership newAdminCurrentMembership = memberships.stream()
                .filter(m -> !m.isDeleted()
                        && m.getMember().getId().equals(newAdmin.getId()) && m.getRole() == OrganizationRole.AGENT)
                .findFirst()
                .orElseThrow(() ->
                        new OrganizationMemberNotFound(
                                "Email account is not a staff agent of the organization."));

//        newAdminCurrentMembership.setDeleted(true); //todo do this after invitation is accepted

        organizationMembershipRepository.save(newAdminCurrentMembership);

        // Creating invitation for new admin
        OrganizationInvitation newAdminInvitation = new OrganizationInvitation();
        String inviteCode= generateInvitationCode();
        newAdminInvitation.setInviteCode(inviteCode);
        newAdminInvitation.setOrganization(organization);
        newAdminInvitation.setRole(OrganizationRole.ADMIN);
        newAdminInvitation.setInvitedBy(currentUser);
        newAdminInvitation.setInvitedUser(newAdmin);
        newAdminInvitation.setStatus(InvitationStatus.ACTIVE);
        newAdminInvitation.setExpiresAt(Instant.now().plus(48, ChronoUnit.HOURS));

        organizationInvitationRepository.save(newAdminInvitation);

        // sending email to the new admin's mail id regarding the invitation
        // todo Future update can add async processing of email sending to avoid failure of invitation creation because of email service down
        try {
            String to = newAdmin.getEmail();
            String subject = "HelpDesk App: Organization Admin Invitation";
            String message = "Hello " + newAdmin.getName() + ",\n" + "You have been invited to become an Admin for your member organization : " + organization.getName() + "\n" + "Please accept this invitation by logging in to HelpDesk App and clicking on 'Accept Invitation' in the Invitations section on your Dashboard. Please note that this invitation is valid for next 48 hours";
            mailService.sendSimpleMail(to, subject, message);
        }
        catch(Exception e){
            throw new EmailException("Failed to send e-mail to the user");
        }

        InviteResponseDTO  newAdminInvitationDTO = new InviteResponseDTO();
        newAdminInvitationDTO.setInviteCode(inviteCode);
        newAdminInvitationDTO.setInviteeEmail(newAdmin.getEmail());
        newAdminInvitationDTO.setInviteeName(newAdmin.getName());
        newAdminInvitationDTO.setInviteStatus(InvitationStatus.ACTIVE.toString());
        newAdminInvitationDTO.setInvitedAt(Instant.now());
        newAdminInvitationDTO.setOrganizationIdentifier(organization.getOrganizationIdentifier());
        newAdminInvitationDTO.setOrganizationName(organization.getName());
        newAdminInvitationDTO.setOrganizationRole(OrganizationRole.ADMIN.toString());
        newAdminInvitationDTO.setInviteAcceptedOrRejectedAt(null);
        return newAdminInvitationDTO;

    }



    @Transactional
    public List<OrganizationResponseDTO> getOrganizations(){
        User currentUser = getCurrentUserFromSession();
        List<Organization> organizations = organizationRepository.findByMemberships_Member_EmailAndIsDeletedFalseAndMemberships_IsDeletedFalse(currentUser.getEmail());
        List<OrganizationResponseDTO> responseDTOs = new ArrayList<>();
        for(Organization organization: organizations){
            responseDTOs.add(EntityDTOMapper.toOrganizationResponseDTO(organization));
        }
        return responseDTOs;
    }


    @Transactional //todo Pending accessToken check before continuing the process
    public DeletedOrganizationResponseDTO deActivateOrganization(String adminAccessToken, String slug){
        User currentUser = getCurrentUserFromSession();
        Organization organization = organizationRepository.findByOrganizationIdentifierAndAdminsAndIsDeletedFalse(slug, currentUser).orElseThrow(()-> new OrganizationNotFoundException("Organization not found Or User is not an Admin"));
        organization.setDeleted(true);
        organizationRepository.save(organization);
        DeletedOrganizationResponseDTO responseDTO =  new DeletedOrganizationResponseDTO();
        responseDTO.setName(organization.getName());
        responseDTO.setOrganizationIdentifier(organization.getOrganizationIdentifier());
        responseDTO.setContactEmail(organization.getContactEmail());
        responseDTO.setContactPhone(organization.getContactPhone());
        responseDTO.setDescription(organization.getDescription());
        return responseDTO;

    }



    public void sendEmailOtpForVerification(String to, String subject, String body) {
        try {
            String otp = EmailUtil.generateOTP();
            body += "Below is your OTP for verifying that the action of admin change is intended and authorized by you: \n\n" + otp + "\n\nThis OTP is valid for 5 minutes. Please do not share the otp with anyone.";
            mailService.sendSimpleMail(to,subject,body);
            redisTemplate.opsForValue().set(to, otp,  5,
                    TimeUnit.MINUTES);
        }
        catch(Exception e){
            throw new EmailException("Error sending email to the user.");
        }

    }


    public boolean verifyInitialAdminAccessToken(
            String token,
            String currentUserEmail
    ) {

        try {

            SecretKey key = Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(jwtSecret)
            );

            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.getSubject().equals(currentUserEmail)
                    && claims.get("verificationStatus", String.class)
                    .equals("UNVERIFIED")
                    && claims.get("purpose", String.class)
                    .equals("INITIAL_ADMIN_VERIFICATION");

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims verifyFinalAdminAccessToken(
            String token,
            String currentUserEmail
    ) {

        try {

            SecretKey key = Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(jwtSecret)
            );

            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if(!(claims.getSubject().equals(currentUserEmail)
                    && claims.get("verificationStatus", String.class)
                    .equals("VERIFIED")
                    && claims.get("purpose", String.class)
                    .equals("FINAL_ADMIN_VERIFICATION"))){
                throw new UnAuthorizedAccessException("User unauthorized to perform this action");
            }
            return claims;

        } catch (JwtException | IllegalArgumentException e) {
            throw new  UnAuthorizedAccessException("User unauthorized to perform this action");
        }
    }

// helper method
public String generateInvitationCode() {

    String code;

    do {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < 16; i++) {

            if (i > 0 && i % 4 == 0) {
                builder.append("-");
            }

            builder.append(CHARACTERS.charAt(
                    RANDOM.nextInt(CHARACTERS.length())
            ));
        }

        code = builder.toString();

    } while (organizationInvitationRepository.existsByInviteCode(code));

    return code;
}

}




//
//
// && claims.get("organization", String.class)
//                    .equals(organizationSlug)
//                    && claims.get("actionType", String.class)
//                    .equals(actionType.name())

//
//        // Change Admin update for organization
//        if (newAdminEmail!=null && !newAdminEmail.isBlank()) {
//
//newAdminEmail = newAdminEmail.trim();
//
//User newAdmin = userRepository.findByEmailAndIsDeletedFalse(newAdminEmail)
//        .orElseThrow(() ->
//                new UserNotFoundException("Invalid or unregistered email id entered."));
//
//        if (newAdmin.getId().equals(currentUser.getId())) {
//        throw new IllegalArgumentException("Given account is already an admin");
//        }
//
//List<OrganizationMembership> memberships = organization.getMemberships();
//
//OrganizationMembership previousAdminMembership = memberships.stream()
//        .filter(m -> !m.isDeleted()
//                && m.getMember().getId().equals(currentUser.getId())
//                && m.getRole() == OrganizationRole.ADMIN)
//        .findFirst()
//        .orElseThrow(() ->
//                new OrganizationMemberNotFound("Current admin membership not found"));
//
//OrganizationMembership existingNewAdminMembership = memberships.stream()
//        .filter(m -> !m.isDeleted()
//                && m.getMember().getId().equals(newAdmin.getId()) && m.getRole() == OrganizationRole.AGENT)
//        .findFirst()
//        .orElseThrow(() ->
//                new OrganizationMemberNotFound(
//                        "Email account is not a staff agent of the organization."));
//
//
//
//        previousAdminMembership.setDeleted(true);
//        existingNewAdminMembership.setDeleted(true);
//
//        organizationMembershipRepository.save(previousAdminMembership);
//        organizationMembershipRepository.save(existingNewAdminMembership);
//
//// Create AGENT membership for previous admin
//OrganizationMembership previousAdminAgentMembership = new OrganizationMembership();
//        previousAdminAgentMembership.setOrganization(organization);
//        previousAdminAgentMembership.setMember(currentUser);
//        previousAdminAgentMembership.setRole(OrganizationRole.AGENT);
//        previousAdminAgentMembership.setDeleted(false);
//
//
//// Create ADMIN membership for new admin
//OrganizationMembership newAdminMembership = new OrganizationMembership();
//        newAdminMembership.setOrganization(organization);
//        newAdminMembership.setMember(newAdmin);
//        newAdminMembership.setRole(OrganizationRole.ADMIN);
//        newAdminMembership.setDeleted(false);
//
//        organizationMembershipRepository.save(previousAdminAgentMembership);
//        organizationMembershipRepository.save(newAdminMembership);
//
//        organization.getMemberships().add(previousAdminAgentMembership);
//        organization.getMemberships().add(newAdminMembership);
//
//        organization.setAdmin(newAdmin);

//// Create ADMIN membership for new admin
//OrganizationMembership newAdminMembership = new OrganizationMembership();
//        newAdminMembership.setOrganization(organization);
//        newAdminMembership.setMember(newAdmin);
//        newAdminMembership.setRole(OrganizationRole.ADMIN);
//        newAdminMembership.setDeleted(false);
//
//        organizationMembershipRepository.save(previousAdminAgentMembership);
//        organizationMembershipRepository.save(newAdminMembership);
//
//        organization.getMemberships().add(previousAdminAgentMembership);
//        organization.getMemberships().add(newAdminMembership);
//
//        organization.setAdmin(newAdmin);
//    }
