package com.apisentinel.service;

import com.apisentinel.dto.request.LoginRequest;
import com.apisentinel.dto.request.RegisterRequest;
import com.apisentinel.dto.response.AuthResponse;
import com.apisentinel.entity.Role;
import com.apisentinel.entity.User;
import com.apisentinel.enums.RoleType;
import com.apisentinel.exception.DuplicateResourceException;
import com.apisentinel.repository.RefreshTokenRepository;
import com.apisentinel.repository.RoleRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.jwt.JwtTokenProvider;
import com.apisentinel.service.impl.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private UserDetailsService userDetailsService;
    @InjectMocks private AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "jwtExpiration", 86400000L);
        ReflectionTestUtils.setField(authService, "refreshExpiration", 604800000L);
    }

    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("test@test.com");
        req.setUsername("testuser");
        req.setPassword("Test@1234");

        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void register_ShouldThrowException_WhenUsernameAlreadyExists() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@test.com");
        req.setUsername("existinguser");
        req.setPassword("Test@1234");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Username already taken");
    }

    @Test
    void register_ShouldSucceed_WithValidData() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@test.com");
        req.setUsername("newuser");
        req.setPassword("Test@1234");
        req.setFirstName("John");
        req.setLastName("Doe");

        Role devRole = Role.builder().id(1L).name(RoleType.DEVELOPER).build();
        User savedUser = User.builder()
                .id(1L).username("newuser").email("new@test.com")
                .password("hashed").roles(Set.of(devRole)).build();

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(roleRepository.findByName(RoleType.DEVELOPER)).thenReturn(Optional.of(devRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        org.springframework.security.core.userdetails.UserDetails ud =
                org.springframework.security.core.userdetails.User.builder()
                        .username("new@test.com").password("hashed")
                        .authorities("ROLE_DEVELOPER").build();

        when(userDetailsService.loadUserByUsername("new@test.com")).thenReturn(ud);
        when(jwtTokenProvider.generateToken(ud)).thenReturn("jwt-token");
        when(refreshTokenRepository.save(any())).thenReturn(null);

        AuthResponse response = authService.register(req);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getUser().getEmail()).isEqualTo("new@test.com");
        verify(userRepository).save(any(User.class));
    }
}
