package com.svetlecic.saldo.auth.api;

import com.svetlecic.saldo.auth.dto.UserResponse;
import com.svetlecic.saldo.auth.mapper.AuthMapper;
import com.svetlecic.saldo.common.exception.ProblemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
class AuthController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final AuthMapper authMapper;

    @Operation(summary = "Get the signed-in user")
    @ApiResponse(responseCode = "200", description = "Signed-in user")
    @ApiResponse(responseCode = "401", description = "Not signed in",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @GetMapping("/me")
    UserResponse getCurrentUser(@AuthenticationPrincipal UserDetails user) {

        return authMapper.toUserResponse(user);
    }
}
