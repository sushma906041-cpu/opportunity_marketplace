package main.java.com.platform.ecom.auth.dto;

import lombok.Getter;
import lombok.Setter;
import main.java.com.platform.ecom.auth.entity.Role;

@Getter
@Setter
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private Long userId;
    private String name;
    private String email;
    private Role role;



    // Constructor, getters and setters
    public AuthResponse(
            String accessTokentoken,
            String tokenType,
            Long id,
            String name,
            String email,
            Role role
    ) {
        this.accessToken = accessTokentoken;
        this.tokenType = tokenType;
        this.userId = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

}
