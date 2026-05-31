package com.example.session10.model.dto.reponse;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserRegisterResponse {

    private String username;

    private String fullName;

    private String email;

    private String role ;
}
