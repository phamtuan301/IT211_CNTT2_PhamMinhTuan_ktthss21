package com.example.base_spring_boot.models.dtos.res;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class TokenRefreshResponse {

    private String accessToken;

    private String refreshToken;
}