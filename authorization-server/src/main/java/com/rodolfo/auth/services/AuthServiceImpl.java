package com.rodolfo.auth.services;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rodolfo.auth.dto.LoginRequest;
import com.rodolfo.auth.dto.TokenResponse;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.KeyType;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserDetailsService userDetailsService;

    private final RSAKey rsaKey;

    public AuthServiceImpl(UserDetailsService userDetailsService, JWKSource<SecurityContext> jwkSource) {
        this.userDetailsService = userDetailsService;
        try {
            JWKSelector jwkSelector = new JWKSelector(
                    new JWKMatcher.Builder().keyType(KeyType.RSA).build()
            );
            var jwks = jwkSource.get(jwkSelector, null);
            if (jwks == null || jwks.isEmpty())
                throw new RuntimeException("No se pudo obtener la clave RSA");
            rsaKey = (RSAKey) jwks.get(0);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo obtener la clave RSA");
        }
    }

    @Override
    public TokenResponse autenticar(LoginRequest request) throws Exception {
        log.info("Cargando usuario {}", request.username());
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());

        if (userDetails == null || !new BCryptPasswordEncoder().matches(
                request.password(), userDetails.getPassword()) ) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        Instant now = Instant.now();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()//Claims los datos. Esto es el Payload
                .issuer("http://localhost:9000")//emsior
                .subject(userDetails.getUsername())//usuario
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(3600)))//Tiempo de duracion en segundos
                .jwtID(UUID.randomUUID().toString())//Id del Token
                .claim("roles", userDetails.getAuthorities()//Lo que se desea poner: roles, datos
                        .stream().map(authority -> authority.getAuthority()).toList())
                .build();

        SignedJWT signedJWT = new SignedJWT(//Header
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(rsaKey.getKeyID()).build(),
                claimsSet
        );

        JWSSigner signer = new RSASSASigner(rsaKey.toPrivateKey());//Signature
        signedJWT.sign(signer);//Firma del token

        return new TokenResponse(signedJWT.serialize());
    }
}
