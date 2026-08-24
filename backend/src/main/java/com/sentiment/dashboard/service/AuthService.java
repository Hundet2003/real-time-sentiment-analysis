package com.sentiment.dashboard.service;

import java.time.LocalDateTime;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.sentiment.dashboard.dto.GoogleCompleteRegistrationRequest;
import com.sentiment.dashboard.dto.LoginRequest;
import com.sentiment.dashboard.dto.LoginResponse;
import com.sentiment.dashboard.dto.ResetPasswordRequest;
import com.sentiment.dashboard.dto.VerifyOtpRequest;
import com.sentiment.dashboard.enums.Role;
import com.sentiment.dashboard.model.PendingRegistration;
import com.sentiment.dashboard.model.User;

@Service
public class AuthService {

    @Autowired
    private PendingRegistrationService pendingRegistrationService;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${google.client.id}")
    private String googleClientId;

    public void sendRegistrationOtp(String email) {

        String otp = otpService.generateOtp();

        otpService.saveOtp(email, otp, "REGISTER");

        emailService.sendEmail(
                email,
                "Email Verification OTP",
                "Your OTP is: " + otp + "\n\nThis OTP is valid for 5 minutes.");
    }

    /**
     * Step 1 of login: validate email/password/role and, if correct,
     * send a fresh OTP to the user's email instead of issuing a token
     * straight away.
     */
    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        User user = userService.findByEmail(request.getEmail());

        if (!user.isActive()) {
            throw new RuntimeException(
                    "Your account has been disabled by the admin. Please contact the admin for assistance.");
        }

        if (!user.getRole().toString().equalsIgnoreCase(request.getRole())) {
            throw new RuntimeException("Invalid role selected.");
        }

        // Admins skip OTP verification and log in directly.
        if (user.getRole() == Role.ADMIN) {

            String adminToken = jwtService.generateToken(
                    user.getEmail(),
                    user.getRole().toString());

            return new LoginResponse(
                    adminToken,
                    user.getRole().toString(),
                    user.getUsername(),
                    user.getEmail());
        }

        String otp = otpService.generateOtp();

        otpService.saveOtp(user.getEmail(), otp, "LOGIN");

        emailService.sendEmail(
                user.getEmail(),
                "Login Verification OTP",
                "Your OTP to complete login is: " + otp
                        + "\n\nThis OTP is valid for 5 minutes.");

        return LoginResponse.otpRequired(
                user.getEmail(),
                "OTP sent to your email. Please verify to continue.");
    }

    /**
     * Step 2 of login: verify the OTP that was sent in step 1 and, if
     * valid, issue the JWT.
     */
    public LoginResponse verifyLoginOtp(VerifyOtpRequest request) {

        boolean verified = otpService.verifyOtp(
                request.getEmail(),
                request.getOtp(),
                "LOGIN");

        if (!verified) {
            throw new RuntimeException("Invalid or Expired OTP.");
        }

        User user = userService.findByEmail(request.getEmail());

        if (!user.isActive()) {
            throw new RuntimeException(
                    "Your account has been disabled by the admin. Please contact the admin for assistance.");
        }

        otpService.deleteOtp(request.getEmail());

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().toString());

        return new LoginResponse(
                token,
                user.getRole().toString(),
                user.getUsername(),
                user.getEmail());
    }

    /**
     * Handles "Continue with Google". Verifies the Google ID token sent by
     * the frontend. If the user already exists, logs them in directly
     * (no OTP needed for Google Sign-In). If this is their first time,
     * tells the frontend to redirect to a "complete registration" form.
     */
    public LoginResponse googleLogin(String idToken) {

        GoogleIdToken.Payload payload = verifyGoogleToken(idToken);

        String email = payload.getEmail();

        if (!userService.isEmailExists(email)) {
            return LoginResponse.needsRegistration(
                    email,
                    "Please complete your registration to continue.");
        }

        User user = userService.findByEmail(email);

        if (!user.isActive()) {
            throw new RuntimeException(
                    "Your account has been disabled by the admin. Please contact the admin for assistance.");
        }

        if (!user.isProfileComplete()) {
            return LoginResponse.needsRegistration(
                    email,
                    "Please complete your registration to continue.");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().toString());

        return new LoginResponse(
                token,
                user.getRole().toString(),
                user.getUsername(),
                user.getEmail());
    }

    /**
     * Completes registration for a brand-new Google Sign-In user and
     * immediately logs them in.
     */
    public LoginResponse completeGoogleRegistration(GoogleCompleteRegistrationRequest request) {

        GoogleIdToken.Payload payload = verifyGoogleToken(request.getIdToken());

        String email = payload.getEmail();

        if (userService.isEmailExists(email)) {
            throw new RuntimeException("Email already registered.");
        }

        if (userService.isUserIdExists(request.getUserId())) {
            throw new RuntimeException("User ID already exists.");
        }

        User user = new User();

        user.setUserId(request.getUserId());
        user.setUsername(request.getUsername());
        user.setMobileNumber(request.getMobileNumber());
        user.setEmail(email);
        user.setBusinessType(
                "Other".equalsIgnoreCase(request.getBusinessType())
                        ? request.getOtherBusinessType()
                        : request.getBusinessType());
        user.setRole(Role.CLIENT);
        user.setProvider("GOOGLE");
        user.setActive(true);
        user.setEmailVerified(true);
        user.setProfileComplete(true);
        user.setFirstLogin(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        // Google users can now also set a real password, so they can log
        // in with either Google or email/password afterwards.
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userService.saveGoogleUser(user);

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().toString());

        return new LoginResponse(
                token,
                user.getRole().toString(),
                user.getUsername(),
                user.getEmail());
    }

    private GoogleIdToken.Payload verifyGoogleToken(String idTokenString) {

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);

            if (idToken == null) {

                // Manually decode the token (without verifying signature) so
                // we can log *why* it failed instead of a generic error.
                try {
                    GoogleIdToken unverified = GoogleIdToken.parse(
                            GsonFactory.getDefaultInstance(), idTokenString);

                    System.out.println("=== Google token verification failed ===");
                    System.out.println("Token audience (aud): " + unverified.getPayload().getAudience());
                    System.out.println("Expected audience:    " + googleClientId);
                    System.out.println("Token issuer (iss):   " + unverified.getPayload().getIssuer());
                    System.out.println("Token expired at:     " + unverified.getPayload().getExpirationTimeSeconds());
                    System.out.println("Current server time:  " + (System.currentTimeMillis() / 1000));
                    System.out.println("=========================================");

                } catch (Exception parseEx) {
                    System.out.println("Could not even parse the token: " + parseEx.getMessage());
                }

                throw new RuntimeException("Invalid Google token.");
            }

            return idToken.getPayload();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify Google token: " + e.getMessage());
        }
    }

    public boolean verifyRegistrationOtp(VerifyOtpRequest request) {

        boolean verified = otpService.verifyOtp(
                request.getEmail(),
                request.getOtp(),
                request.getPurpose());

        if (!verified) {
            return false;
        }

        PendingRegistration pending =
                pendingRegistrationService.getByEmail(request.getEmail());

        User user = new User();

        user.setUserId(pending.getUserId());
        user.setUsername(pending.getUsername());
        user.setMobileNumber(pending.getMobileNumber());
        user.setEmail(pending.getEmail());
        user.setPassword(pending.getPassword());
        user.setBusinessType(pending.getBusinessType());
        user.setOtherBusinessType(pending.getOtherBusinessType());

        userService.registerUser(user);

        pendingRegistrationService.delete(request.getEmail());

        otpService.deleteOtp(request.getEmail());

        return true;
    }

    public void forgotPassword(String email) {

        if (!userService.isEmailExists(email)) {
            throw new RuntimeException("Email not registered.");
        }

        String otp = otpService.generateOtp();

        otpService.saveOtp(email, otp, "FORGOT_PASSWORD");

        emailService.sendEmail(
                email,
                "Password Reset OTP",
                "Your OTP to reset your password is: "
                        + otp
                        + "\n\nThis OTP is valid for 5 minutes.");
    }

    public void resetPassword(ResetPasswordRequest request) {

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match.");
        }

        boolean verified = otpService.verifyOtp(
                request.getEmail(),
                request.getOtp(),
                "FORGOT_PASSWORD");

        if (!verified) {
            throw new RuntimeException("Invalid or Expired OTP.");
        }

        userService.updatePassword(
                request.getEmail(),
                request.getNewPassword());

        otpService.deleteOtp(request.getEmail());
    }
}
