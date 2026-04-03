// package com.skillswap.model.dto.response;

// import lombok.*;

// @Data
// @Builder
// @NoArgsConstructor
// @AllArgsConstructor
// public class AuthResponse {
//     private String token;
//     private String type = "Bearer";
//     private UserResponse user;
// }


package com.skillswap.model.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type;
    private UserResponse user;
}