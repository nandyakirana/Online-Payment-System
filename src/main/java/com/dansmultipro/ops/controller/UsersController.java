package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.user.*;
import com.dansmultipro.ops.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UsersController {
    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @PostMapping("/register-admin")
    public ResponseEntity<CreateResponseDto> registerAdmin(
            @Valid @RequestBody CreatePaymentGatewayUserRequestDto request){
        CreateResponseDto response = userService.registerAdmin(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyAuthority('CUSTOMER')")
    @PostMapping("/register-customer")
    public ResponseEntity<CreateResponseDto> registerCustomer(
            @Valid @RequestBody CreateCustomerRequestDto request){
        CreateResponseDto response = userService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/verify")
    public ResponseEntity<CommonResponseDto> verify(@RequestParam String email,
                                                    @RequestParam String code){
        CommonResponseDto response = userService.verify(email, code);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<PaginationResponseDto<UserResponseDto>> getAllUser(@RequestParam (defaultValue = "1") Integer page,
                                                                             @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<UserResponseDto> response = userService.getAllUser(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity<UpdateResponseDto> updateUser(
            @Valid @RequestBody UpdateUserRequestDto request) {
        UpdateResponseDto response  = userService.updateUser(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/change-password")
    public ResponseEntity<UpdateResponseDto> changePassword(
            @Valid @RequestBody ChangePasswordRequestDto request) {
        UpdateResponseDto response  = userService.changePassword(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @DeleteMapping
    public ResponseEntity<CommonResponseDto> deleteUser(String id) {
        CommonResponseDto response = userService.deleteUser(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
