package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.AuthRequest;
import com.ChatApp.ChatApplicationProject.dto.request.TokenRequest;
import com.ChatApp.ChatApplicationProject.dto.response.AuthResponse;
import com.ChatApp.ChatApplicationProject.dto.response.TokenResponse;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.Token;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {
    UserRepository userRepository;

    @NonFinal
    @Value("${jwt.key}")
    protected String CHU_KY;

    public TokenResponse checkToken(TokenRequest request) throws JOSEException, ParseException {
        var token = request.getToken();

        JWSVerifier verifier = new MACVerifier(CHU_KY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expDate = signedJWT.getJWTClaimsSet().getExpirationTime();

        var flag = signedJWT.verify(verifier);

        return TokenResponse.builder()
                .valid(flag && expDate.after(new Date()))
                .build();
    }

    public AuthResponse authenticate(AuthRequest authRequest) {
        var u = userRepository.findByUsername(authRequest.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(5);

        boolean flag = passwordEncoder.matches(authRequest.getPassword(), u.getPassword());

        if (!flag) {
            throw new AppException(ErrorCode.USER_KHONG_XAC_THUC);
        }

        var token = generateToken(u);

        //Sau khi dang nhap thi set online cho user
        u.setStatus(UserStatus.ONLINE);
        userRepository.save(u);

        return AuthResponse.builder()
                .token(token)
                .authenticated(flag)
                .build();
    }

    private String generateToken(User u) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(u.getUsername())
                .issuer("koii")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli()
                ))
                .claim("scope", buildScope(u))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(CHU_KY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Tạo token không thành công", e);
            throw new RuntimeException(e);
        }
    }

    private String buildScope(User u){
        StringJoiner stringJoiner = new StringJoiner(" ");

        if(!CollectionUtils.isEmpty(u.getRoles())) {
            u.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if(!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permission -> {stringJoiner.add(permission.getName());});
                }
            });
        }
        return stringJoiner.toString();
    }
}
