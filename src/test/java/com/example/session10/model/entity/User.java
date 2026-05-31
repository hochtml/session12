package com.example.session10.model.entity;

import com.example.session10.constant.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String username;
    private String password;
    private String fullName;
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    // === BỔ SUNG CÁC TRƯỜNG NÀY ĐỂ HẾT BÁO ĐỎ TRONG SERVICE ===
    private boolean enabled;          // Trạng thái kích hoạt tài khoản
    private String otpCode;           // Mã OTP
    private LocalDateTime otpExpiration; // Thời gian hết hạn OTP
}