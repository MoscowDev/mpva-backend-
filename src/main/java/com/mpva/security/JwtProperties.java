package com.mpva.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mpva.security.jwt")
public class JwtProperties {

    private String secret;
    private long accessTokenExpiration = 900;     // seconds — 15 min
    private long refreshTokenExpiration = 604800; // seconds — 7 days
    private String issuer = "mpva.ng";
}
