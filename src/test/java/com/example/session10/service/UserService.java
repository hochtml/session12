package com.example.session10.service;

import com.example.session10.constant.Role;
import com.example.session10.model.dto.reponse.UserRegisterResponse;
import com.example.session10.model.dto.request.VerifyOtpRequest;
import com.example.session10.model.entity.User;
import com.example.session10.model.dto.request.UserLoginDTO;
import com.example.session10.model.dto.request.UserRegisterDTO;
import com.example.session10.repository.UserRepository;
import com.example.session10.security.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MailService mailService;
    @Autowired
    private JwtProvider jwtProvider;

    // 1. Đăng ký tài khoản
    public UserRegisterResponse register(UserRegisterDTO userRegisterDTO) {
        // Sinh ra mã otp ngẫu nhiên với 6 chữ số
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        User user = User.builder()
                .username(userRegisterDTO.getUsername())
                .password(passwordEncoder.encode(userRegisterDTO.getPassword()))
                .fullName(userRegisterDTO.getFullName())
                .role(Role.USER)
                .enabled(false)
                .email(userRegisterDTO.getEmail())
                .otpCode(otp)
                .otpExpiration(LocalDateTime.now().plusMinutes(5))
                .build();

        mailService.sendMail(userRegisterDTO.getEmail(), otp);
        User newUser = userRepository.save(user);

        UserRegisterResponse userRegisterResponse = new UserRegisterResponse();
        userRegisterResponse.setUsername(newUser.getUsername());
        userRegisterResponse.setFullName(newUser.getFullName());
        userRegisterResponse.setEmail(newUser.getEmail());
        userRegisterResponse.setRole(newUser.getRole().toString());

        return userRegisterResponse;
    }

    // 2. Đăng nhập
    public <UserLoginResponse> ResponseEntity<?> login(UserLoginDTO userLoginDTO) throws InterruptedException {
        User user = userRepository.findByUsername(userLoginDTO.getUsername());
        Map<String, String> map = new HashMap<>();

        // Trường hợp 1: Không tìm thấy Username
        if (user == null) {
            map.put("error", "Username hoặc password không chính xác !");
            return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
        }

        // Trường hợp 2: Sai mật khẩu
        if (!passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword())) {
            map.put("error", "Username hoặc password không chính xác !");
            return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
        }

        // Trường hợp 3: Tài khoản chưa kích hoạt (enabled = false)
        if (!user.isEnabled()) {
            map.put("error", "Vui lòng active tài khoản trước khi đăng nhập !");
            return new ResponseEntity<>(map, HttpStatus.UNAUTHORIZED);
        }

        UserLoginResponse userLoginResponse = UserLoginResponse.builder()
                .username(user.getUsername())
                .type("Bearer")
                .access_token(jwtProvider.generateToken(user))
                .build();
        return new ResponseEntity<>(userLoginResponse, HttpStatus.OK);
    }

    // 3. Kích hoạt (Verify OTP)
    public String verifyAccount(VerifyOtpRequest request) {
        // LƯU Ý: Nếu hàm findByEmail trong UserRepository trả về Optional<User> thì giữ nguyên .orElse(null)
        // Nếu trả về đối tượng User trực tiếp thì hãy xóa đoạn `.orElse(null)` đi.
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            return "Không tìm thấy tài khoản nào có email là : " + request.getEmail();
        }

        if (user.isEnabled()) {
            return "Tài khoản đã được kích hoạt trước đó rồi.";
        }

        // Check thời gian hết hạn OTP
        if (user.getOtpExpiration().isBefore(LocalDateTime.now())) {
            String otp = String.valueOf(new Random().nextInt(900000) + 100000);
            user.setOtpCode(otp);
            user.setOtpExpiration(LocalDateTime.now().plusMinutes(5));
            userRepository.save(user);
            mailService.sendMail(request.getEmail(), otp);
            return "Mã OTP đã hết hạn. Hệ thống đã gửi lại mã OTP mới, vui lòng kiểm tra email!";
        }

        // Check mã OTP
        if (!user.getOtpCode().equals(request.getOtp())) {
            return "Mã OTP không chính xác.";
            // Thay vì throw RuntimeException làm crash luồng chạy, trả về chuỗi thông báo sẽ đồng bộ hơn với các logic trên.
        }

        // Kích hoạt thành công
        user.setEnabled(true);
        user.setOtpCode(null); // Xóa OTP cũ
        user.setOtpExpiration(null);
        userRepository.save(user);

        return "Kích hoạt tài khoản thành công! Bạn có thể đăng nhập ngay bây giờ.";
    }
}