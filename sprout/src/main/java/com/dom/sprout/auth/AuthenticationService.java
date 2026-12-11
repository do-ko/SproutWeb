package com.dom.sprout.auth;

import com.dom.sprout.config.JwtService;
import com.dom.sprout.dao.UserRepository;
import com.dom.sprout.entity.Role;
import com.dom.sprout.entity.user.User;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service responsible for user registration, credential authentication and JWT access token
 * generation.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  /**
   * Registers a new user with an encoded password and the default user role. Generates a JWT access
   * token after successful registration.
   *
   * @param request the user registration details
   * @return the authentication response containing the generated JWT access token
   */
  public AuthenticationResponse register(RegisterRequest request) {
    var user =
        User.builder()
            .firstname(request.getFirstname())
            .lastname(request.getLastname())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(Role.USER)
            .build();
    userRepository.save(user);
    var jwtToken = jwtService.generateToken(user);
    return AuthenticationResponse.builder().token(jwtToken).build();
  }

  /**
   * Authenticates a user using the provided email address and password. Generates a JWT access
   * token upon successful authentication.
   *
   * @param request the user authentication credentials
   * @return the authentication response containing the generated JWT access token
   * @throws AuthenticationException if authentication fails
   * @throws NoSuchElementException if the user cannot be found
   */
  public AuthenticationResponse authenticate(AuthenticationRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
    var user = userRepository.findByEmail(request.getEmail()).orElseThrow();
    var jwtToken = jwtService.generateToken(user);
    return AuthenticationResponse.builder().token(jwtToken).build();
  }
}
