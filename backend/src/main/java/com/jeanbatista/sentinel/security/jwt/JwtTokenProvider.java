package com.jeanbatista.sentinel.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.services.SystemConfigService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.*;

@Service
public class JwtTokenProvider {

    private static final long ONE_HOUR_IN_MS = 3_600_000L;

    @Value("${security.jwt.token.secret-key}")
    private String key;

    @Value("${security.jwt.token.expire-length}")
    private Long validityTimeInMilliseconds;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private SystemConfigService systemConfigService;

    private Algorithm algorithm = null;

    @PostConstruct
    protected void init() {
        this.key = Base64.getEncoder().encodeToString(key.getBytes());
        this.algorithm = Algorithm.HMAC256(key.getBytes());
    }

    public UserAuthInfoResponseDto createToken(UUID id, String fullName, String username, Set<UserRole> roles) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + getValidityInMilliseconds());
        String issueUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        String token = JWT.create()
                .withClaim("id", id.toString())
                .withClaim("fullName", fullName)
                .withClaim("roles", roles.stream().map(UserRole::name).toList())
                .withIssuedAt(now)
                .withExpiresAt(validity)
                .withSubject(username)
                .withIssuer(issueUrl)
                .sign(algorithm);

        return new UserAuthInfoResponseDto(id, fullName, username, roles, token);
    }

    public UserAuthInfoResponseDto refreshToken(String refreshToken) {
        if(!refreshToken.contains("Bearer ")) throw new InvalidTokenException("Token JWT inválido");
        String token = refreshToken.substring("Bearer ".length());
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT decodedJWT = verifier.verify(token);

        UUID id = UUID.fromString(decodedJWT.getClaim("id").asString());
        String fullName = decodedJWT.getClaim("fullName").asString();
        String username = decodedJWT.getSubject();
        Set<UserRole> roles = new HashSet<>(decodedJWT.getClaim("roles").asList(UserRole.class));

        return createToken(id, fullName, username, roles);
    }

    public Authentication getAuthentication(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT decodedJWT = verifier.verify(token);
        UserDetails userDetails = this.userDetailsService.loadUserByUsername(decodedJWT.getSubject());
        return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
    }

    public boolean validateToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(algorithm).build();
            verifier.verify(token);
            return true;
        } catch(Exception e) {
            return false;
        }
    }

    private long getValidityInMilliseconds() {
        int defaultHours = (int) (validityTimeInMilliseconds / ONE_HOUR_IN_MS);
        if (defaultHours <= 0) {
            defaultHours = 24;
        }

        int hours = systemConfigService.getInteger(
                SystemConfigKey.JWT_EXPIRATION_HOURS,
                defaultHours
        );

        if (hours <= 0) {
            hours = defaultHours;
        }

        return hours * ONE_HOUR_IN_MS;
    }

}