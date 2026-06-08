package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.user.*;
import com.dansmultipro.ops.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    User findByEmail(String email);

    CreateResponseDto registerAdmin(CreatePaymentGatewayUserRequestDto request);

    CreateResponseDto registerCustomer(CreateCustomerRequestDto request);

    CommonResponseDto verify(String email, String code);

    PaginationResponseDto<UserResponseDto> getAllUser(Integer page, Integer size);

    UpdateResponseDto updateUser(UpdateUserRequestDto request);

    UpdateResponseDto changePassword(ChangePasswordRequestDto request);

    CommonResponseDto deleteUser(String id);
}
