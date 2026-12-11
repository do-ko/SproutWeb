package com.dom.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dom.sprout.auth.AuthenticationRequest;
import com.dom.sprout.auth.AuthenticationResponse;
import com.dom.sprout.auth.AuthenticationService;
import com.dom.sprout.auth.RegisterRequest;
import com.dom.sprout.config.JwtService;
import com.dom.sprout.dao.UserRepository;
import com.dom.sprout.entity.Role;
import com.dom.sprout.entity.user.User;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Unit tests for user registration and authentication using mocked dependencies. */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

  private static final String EMAIL = "test@example.com";
  private static final String FIRSTNAME = "John";
  private static final String LASTNAME = "Smith";
  private static final String PASSWORD = "TestPassword123!";
  private static final String ENCODED_PASSWORD = "encoded-password";
  private static final String JWT_TOKEN = "test-jwt-token";

  @Mock private UserRepository userRepository;

  @Mock private PasswordEncoder passwordEncoder;

  @Mock private JwtService jwtService;

  @Mock private AuthenticationManager authenticationManager;

  @InjectMocks private AuthenticationService authenticationService;

  private User user;
  private RegisterRequest registerRequest;
  private AuthenticationRequest authenticationRequest;

  @BeforeEach
  void setUp() {
    user =
        User.builder()
            .firstname(FIRSTNAME)
            .lastname(LASTNAME)
            .email(EMAIL)
            .password(ENCODED_PASSWORD)
            .role(Role.USER)
            .build();

    registerRequest =
        RegisterRequest.builder()
            .firstname(FIRSTNAME)
            .lastname(LASTNAME)
            .email(EMAIL)
            .password(PASSWORD)
            .build();

    authenticationRequest = AuthenticationRequest.builder().email(EMAIL).password(PASSWORD).build();
  }

  @Test
  void shouldRegisterUser() {
    when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);

    when(jwtService.generateToken(any(User.class))).thenReturn(JWT_TOKEN);

    AuthenticationResponse response = authenticationService.register(registerRequest);

    assertThat(response.getToken()).isEqualTo(JWT_TOKEN);

    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

    verify(userRepository).save(userCaptor.capture());

    User savedUser = userCaptor.getValue();

    assertThat(savedUser.getFirstname()).isEqualTo(FIRSTNAME);
    assertThat(savedUser.getLastname()).isEqualTo(LASTNAME);
    assertThat(savedUser.getEmail()).isEqualTo(EMAIL);
    assertThat(savedUser.getPassword()).isEqualTo(ENCODED_PASSWORD);
    assertThat(savedUser.getRole()).isEqualTo(Role.USER);

    verify(passwordEncoder).encode(PASSWORD);
    verify(jwtService).generateToken(savedUser);
    verifyNoInteractions(authenticationManager);
  }

  @Test
  void shouldNotGenerateTokenWhenRegistrationFails() {
    when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);

    when(userRepository.save(any(User.class)))
        .thenThrow(new DataIntegrityViolationException("Email already exists"));

    assertThatThrownBy(() -> authenticationService.register(registerRequest))
        .isInstanceOf(DataIntegrityViolationException.class)
        .hasMessage("Email already exists");

    verifyNoInteractions(jwtService, authenticationManager);
  }

  @Test
  void shouldAuthenticateUser() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(jwtService.generateToken(user)).thenReturn(JWT_TOKEN);

    AuthenticationResponse response = authenticationService.authenticate(authenticationRequest);

    assertThat(response.getToken()).isEqualTo(JWT_TOKEN);

    ArgumentCaptor<UsernamePasswordAuthenticationToken> tokenCaptor =
        ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);

    verify(authenticationManager).authenticate(tokenCaptor.capture());

    UsernamePasswordAuthenticationToken authenticationToken = tokenCaptor.getValue();

    assertThat(authenticationToken.getPrincipal()).isEqualTo(EMAIL);
    assertThat(authenticationToken.getCredentials()).isEqualTo(PASSWORD);

    verify(userRepository).findByEmail(EMAIL);
    verify(jwtService).generateToken(user);
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void shouldRejectInvalidCredentials() {
    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenThrow(new BadCredentialsException("Invalid credentials"));

    assertThatThrownBy(() -> authenticationService.authenticate(authenticationRequest))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid credentials");

    verifyNoInteractions(userRepository, jwtService, passwordEncoder);
  }

  @Test
  void shouldRejectDisabledAccount() {
    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenThrow(new DisabledException("Account is disabled"));

    assertThatThrownBy(() -> authenticationService.authenticate(authenticationRequest))
        .isInstanceOf(DisabledException.class)
        .hasMessage("Account is disabled");

    verifyNoInteractions(userRepository, jwtService, passwordEncoder);
  }

  @Test
  void shouldThrowExceptionWhenAuthenticatedUserNotFound() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> authenticationService.authenticate(authenticationRequest))
        .isInstanceOf(NoSuchElementException.class);

    verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));

    verifyNoInteractions(jwtService, passwordEncoder);
  }
}
