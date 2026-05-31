package com.example.session10.model.dto.repose;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserLoginResponse {
    private String username;
    private String type;
    private String access_token;
}