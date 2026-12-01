package com.svetlecic.saldo.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Signed-in user")
public record UserResponse(
    @Schema(description = "Username", example = "luka")
    String username) {

}
