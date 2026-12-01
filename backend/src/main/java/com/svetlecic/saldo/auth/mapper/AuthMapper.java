package com.svetlecic.saldo.auth.mapper;

import com.svetlecic.saldo.auth.dto.UserResponse;
import org.mapstruct.Mapper;
import org.springframework.security.core.userdetails.UserDetails;

@Mapper
public interface AuthMapper {

    UserResponse toUserResponse(UserDetails user);
}
