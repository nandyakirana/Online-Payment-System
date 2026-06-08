package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.exception.InvalidFormatException;
import com.dansmultipro.ops.exception.NotFoundException;
import com.dansmultipro.ops.model.BaseModel;
import com.dansmultipro.ops.repository.UserRepository;
import com.dansmultipro.ops.service.PrincipalService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class BaseService {
    public PrincipalService principalService;

    private UserRepository userRepository;

    @Autowired
    public void setUserRepository(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Autowired
    public void setPrincipalService(PrincipalService principalService) {
        this.principalService = principalService;
    }

    protected <T extends BaseModel> void prepareCreate(T model){
        model.setId(UUID.randomUUID());
        model.setCreatedAt(LocalDateTime.now());
        model.setCreatedBy(principalService.getPrincipal().getId());
    }

    protected  <T extends BaseModel> void prepareUpdate(T model){
        model.setUpdateAt(LocalDateTime.now());
        model.setUpdatedBy(principalService.getPrincipal().getId());
    }

    protected <T extends BaseModel> void prepareRegister(T model){
        var system = userRepository.findByRoleCode(RoleCode.SYSTEM.name())
                        .orElseThrow(() -> new NotFoundException("System is not found"));
        model.setId(UUID.randomUUID());
        model.setCreatedAt(LocalDateTime.now());
        model.setCreatedBy(system.getId());
    }

    protected <T extends BaseModel> void prepareVerify(T model){
        var system = userRepository.findByRoleCode(RoleCode.SYSTEM.name())
                .orElseThrow(() -> new NotFoundException("System is not found"));
        model.setUpdateAt(LocalDateTime.now());
        model.setUpdatedBy(system.getId());
    }

    protected UUID validateId(String id){
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new InvalidFormatException("Invalid UUID");
        }
    }
}
