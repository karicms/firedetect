package com.example.firedetect.services;

import com.example.firedetect.entity.RegisterRequest;
import com.example.firedetect.entity.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    boolean isValidPhoneNumber(String phoneNumber);
    boolean isValidUsername(String username);
    boolean isUsernameTaken(String username);
    boolean isPhoneNumberTaken(String phoneNumber);
    void registerUser(RegisterRequest registerRequest);
    boolean validateLogin(String username, String password);
    String generateToken(String username);
    boolean isStrongPassword(String password);
    boolean updatePassword(String username, String oldPassword, String newPassword);
    String generateVerificationCode();
    boolean sendVerificationCode(String username, String verificationCode);
    boolean delteUser(long id);
    User getUserInfo(String username);
}
