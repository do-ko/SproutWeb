package com.dom.sprout.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller exposing endpoints for user registration and authentication. */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthenticationController {

  private final AuthenticationService authenticationService;

  /**
   * Registers a new user account using the provided registration details.
   *
   * @param request the validated user registration details
   * @return an HTTP response containing a JWT access token and basic user information
   */
  @Operation(
      summary = "Register a new user",
      description = "Creates a new user account with firstname, lastname, email, password.")
  @PostMapping("/register")
  public ResponseEntity<AuthenticationResponse> register(
      @Valid @RequestBody final RegisterRequest request) {
    return ResponseEntity.ok(authenticationService.register(request));
  }

  /**
   * Authenticates a user using their email address and password.
   *
   * @param request the validated user authentication credentials
   * @return an HTTP response containing a JWT access token and basic user information
   */
  @Operation(
      summary = "Login to the app",
      description =
          "Authenticates a user with a valid email and password. "
              + "Returns a JWT access token and basic user information upon "
              + "successful login.")
  @PostMapping("/authenticate")
  public ResponseEntity<AuthenticationResponse> authenticate(
      @Valid @RequestBody final AuthenticationRequest request) {
    return ResponseEntity.ok(authenticationService.authenticate(request));
  }
}
