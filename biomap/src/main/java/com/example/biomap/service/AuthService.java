package com.example.biomap.service;

import com.example.biomap.dto.auth.LoginRequest;
import com.example.biomap.dto.auth.SignUpRequest;
import com.example.biomap.entity.Role;
import com.example.biomap.entity.User;
import com.example.biomap.exception.AppException;
import com.example.biomap.repository.RoleRepository;
import com.example.biomap.repository.UserRepository;
import com.example.biomap.security.JwtTokenProvider;
import com.example.biomap.security.oauth2.GoogleOAuth2UserInfo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);


    @Lazy
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    private static final String DEFAULT_USER_ROLE = "ROLE_USER";

    public String signIn(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        logger.info("使用者 '{}' 登入成功。", loginRequest.getUsername());
        return jwt;
    }

    @Transactional
    public User registerUser(SignUpRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new AppException("錯誤：該使用者名稱已被註冊！");
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new AppException("錯誤：該電子郵件已被註冊！");
        }

        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));

        assignDefaultRoleToUser(user);

        User savedUser = userRepository.save(user);
        logger.info("新使用者 '{}' 註冊成功。", savedUser.getUsername());
        return savedUser;
    }

    //註冊新使用者
    @Transactional
    public User registerNewOAuth2User(GoogleOAuth2UserInfo oAuth2UserInfo) {
        if (userRepository.existsByEmail(oAuth2UserInfo.getEmail())) {
            throw new AppException("錯誤：該電子郵件已被註冊！");
        }

        User user = new User();
        user.setUsername(oAuth2UserInfo.getName() + "_" + UUID.randomUUID().toString().substring(0, 4));
        user.setEmail(oAuth2UserInfo.getEmail());
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setEnabled(true);

        assignDefaultRoleToUser(user);

        User savedUser = userRepository.save(user);
        logger.info("新的 OAuth2 使用者 '{}' (Email: {}) 註冊成功。", savedUser.getUsername(), savedUser.getEmail());
        return savedUser;
    }

    private void assignDefaultRoleToUser(User user) {
        Role userRole = roleRepository.findByName(DEFAULT_USER_ROLE)
                .orElseThrow(() -> {
                    logger.error("系統錯誤：預設使用者角色 '{}' 未在資料庫中設定。", DEFAULT_USER_ROLE);
                    return new AppException("錯誤：找不到使用者角色設定。");
                });
        user.setRole(userRole);
    }
}