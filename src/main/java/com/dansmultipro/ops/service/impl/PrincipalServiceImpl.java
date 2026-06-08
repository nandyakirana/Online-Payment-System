package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.exception.NotFoundException;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.service.PrincipalService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class PrincipalServiceImpl implements PrincipalService {
    @Override
    public AuthorizationPojo getPrincipal() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null){
            throw new NotFoundException("Invalid Login");
        }
        return (AuthorizationPojo) auth.getPrincipal();
    }
}
