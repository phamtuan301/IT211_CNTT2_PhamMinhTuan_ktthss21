package com.example.base_spring_boot.models.dtos.req;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class TokenRefreshRequest {

    private String refreshToken;
}