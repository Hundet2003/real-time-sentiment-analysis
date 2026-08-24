package com.sentiment.dashboard.service;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sentiment.dashboard.model.Otp;
import com.sentiment.dashboard.repository.OtpRepository;

@Service
public class OtpService {

    @Autowired
    private OtpRepository otpRepository;

    public String generateOtp() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    public void saveOtp(String email, String otp, String purpose) {

        otpRepository.deleteByEmail(email);

        Otp otpEntity = new Otp();

        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setPurpose(purpose);
        otpEntity.setVerified(false);
        otpEntity.setCreatedAt(LocalDateTime.now());
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otpEntity);
    }

    public boolean verifyOtp(String email, String otp, String purpose) {

        Otp savedOtp = otpRepository
        .findByEmail(email)
        .orElse(null);

        System.out.println("========== OTP DEBUG ==========");
System.out.println("Email      : " + email);
System.out.println("Purpose    : " + purpose);
System.out.println("Entered OTP: " + otp);

if (savedOtp == null) {
    System.out.println("savedOtp is NULL");
    return false;
}

System.out.println("DB OTP     : " + savedOtp.getOtp());
System.out.println("DB Purpose : " + savedOtp.getPurpose());
System.out.println("Verified   : " + savedOtp.isVerified());
System.out.println("Expiry     : " + savedOtp.getExpiryTime());
System.out.println("Now        : " + LocalDateTime.now());
System.out.println("===============================");

        if (savedOtp == null)
            return false;

        if (savedOtp.isVerified())
            return false;

        if (savedOtp.getExpiryTime().isBefore(LocalDateTime.now()))
            return false;

        if (!savedOtp.getOtp().equals(otp))
            return false;

        savedOtp.setVerified(true);
        otpRepository.save(savedOtp);

        return true;
    }

    public void deleteOtp(String email) {
        otpRepository.deleteByEmail(email);
    }
}