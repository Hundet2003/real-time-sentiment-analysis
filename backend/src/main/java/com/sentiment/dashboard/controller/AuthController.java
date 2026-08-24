package com.sentiment.dashboard.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.sentiment.dashboard.dto.LoginRequest;
import com.sentiment.dashboard.dto.LoginResponse;
import com.sentiment.dashboard.model.User;
import com.sentiment.dashboard.repository.UserRepository;
import com.sentiment.dashboard.service.UserService;
import com.sentiment.dashboard.dto.ApiResponse;
import jakarta.validation.Valid;
import com.sentiment.dashboard.dto.RegisterRequest;
import com.sentiment.dashboard.dto.VerifyOtpRequest;
import com.sentiment.dashboard.service.AuthService;
import com.sentiment.dashboard.service.EmailService;
import com.sentiment.dashboard.service.PendingRegistrationService;
import com.sentiment.dashboard.dto.ForgotPasswordRequest;
import com.sentiment.dashboard.dto.ResetPasswordRequest;
import com.sentiment.dashboard.enums.Role;
import com.sentiment.dashboard.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
private PasswordEncoder passwordEncoder;

@Autowired
private UserRepository userRepository;

    @Autowired
private PendingRegistrationService pendingRegistrationService;

    @Autowired
private AuthService authService;
    @Autowired
    private UserService userService;
    @Autowired
private EmailService emailService;

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(userService.isEmailExists(email));
    }

    @GetMapping("/check-userid")
    public ResponseEntity<Boolean> checkUserId(@RequestParam String userId) {
        return ResponseEntity.ok(userService.isUserIdExists(userId));
    }
   @PostMapping("/send-otp")
public ResponseEntity<String> sendOtp(@RequestParam String email) {

    authService.sendRegistrationOtp(email);

    return ResponseEntity.ok("OTP Sent Successfully");
}
 

@PostMapping("/register")
public ResponseEntity<?> register(
        @Valid @RequestBody RegisterRequest request) {

    try {

        if (userService.isEmailExists(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(false,
                            "Email already registered.", null));
        }

        if (userService.isUserIdExists(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(false,
                            "User ID already exists.", null));
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false,
                            "Passwords do not match.", null));
        }

        pendingRegistrationService.save(request);

        authService.sendRegistrationOtp(request.getEmail());

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "OTP Sent Successfully", null));

    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
  
@GetMapping("/test-email")
public ResponseEntity<String> testEmail(@RequestParam String email) {

    emailService.sendEmail(
            email,
            "RTSA Email Test",
            "Congratulations! Your email configuration is working successfully.");

    return ResponseEntity.ok("Email sent successfully.");
}
@PostMapping("/login")
public ResponseEntity<LoginResponse> login(
        @RequestBody LoginRequest request) {

    // Step 1: validates credentials and sends an OTP. No token yet.
    return ResponseEntity.ok(authService.login(request));
}

@PostMapping("/verify-login-otp")
public ResponseEntity<LoginResponse> verifyLoginOtp(
        @RequestBody VerifyOtpRequest request) {

    // Step 2: verifies the OTP and issues the JWT.
    return ResponseEntity.ok(authService.verifyLoginOtp(request));
}

@PostMapping("/google")
public ResponseEntity<LoginResponse> googleLogin(
        @RequestBody com.sentiment.dashboard.dto.GoogleAuthRequest request) {

    return ResponseEntity.ok(authService.googleLogin(request.getIdToken()));
}

@PostMapping("/google/complete-registration")
public ResponseEntity<LoginResponse> completeGoogleRegistration(
        @RequestBody com.sentiment.dashboard.dto.GoogleCompleteRegistrationRequest request) {

    return ResponseEntity.ok(authService.completeGoogleRegistration(request));
}
@PostMapping("/verify-registration")
public ResponseEntity<?> verifyRegistration(
        @RequestBody VerifyOtpRequest request) {

    boolean verified = authService.verifyRegistrationOtp(request);

    if (!verified) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, "Invalid or Expired OTP", null));
    }

    return ResponseEntity.ok(
            new ApiResponse<>(true, "OTP Verified Successfully", null));
}
@PostMapping("/forgot-password")
public ResponseEntity<ApiResponse<?>> forgotPassword(
        @RequestBody ForgotPasswordRequest request) {

    authService.forgotPassword(request.getEmail());

    return ResponseEntity.ok(
            new ApiResponse<>(true,
                    "Password reset OTP sent successfully.",
                    null));
}
@PostMapping("/reset-password")
public ResponseEntity<ApiResponse<?>> resetPassword(
        @RequestBody ResetPasswordRequest request) {

    authService.resetPassword(request);

    return ResponseEntity.ok(
            new ApiResponse<>(true,
                    "Password changed successfully.",
                    null));
}
@PostMapping("/create-admin")
public String createAdmin(
        @RequestBody(required = false) CreateAdminRequest request) {

    String userId = (request != null && request.getUserId() != null)
            ? request.getUserId() : "ADMIN001";

    String username = (request != null && request.getUsername() != null)
            ? request.getUsername() : "Administrator";

    String email = (request != null && request.getEmail() != null)
            ? request.getEmail() : "jayanthundet03@gmail.com";

    String mobileNumber = (request != null && request.getMobileNumber() != null)
            ? request.getMobileNumber() : "9999999999";

    String password = (request != null && request.getPassword() != null)
            ? request.getPassword() : "Jayant@123";

    if (userRepository.existsByEmail(email)) {
        return "Admin already exists";
    }

    User admin = new User();

    admin.setUserId(userId);
    admin.setUsername(username);
    admin.setEmail(email);
    admin.setMobileNumber(mobileNumber);
    admin.setPassword(passwordEncoder.encode(password));

    admin.setRole(Role.ADMIN);
    admin.setProvider("LOCAL");
    admin.setActive(true);
    admin.setEmailVerified(true);
    admin.setProfileComplete(true);
    admin.setFirstLogin(false);
    admin.setCreatedAt(LocalDateTime.now());
    admin.setUpdatedAt(LocalDateTime.now());

    userRepository.save(admin);

    return "Admin Created Successfully";
}

public static class CreateAdminRequest {

    private String userId;
    private String username;
    private String email;
    private String mobileNumber;
    private String password;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
}
