package com.dansmultipro.ops.service.unit;

import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.user.CreateCustomerRequestDto;
import com.dansmultipro.ops.dto.user.CreatePaymentGatewayUserRequestDto;
import com.dansmultipro.ops.model.PaymentGateway;
import com.dansmultipro.ops.model.PaymentGatewayUser;
import com.dansmultipro.ops.model.Role;
import com.dansmultipro.ops.model.User;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.repository.PaymentGatewayRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.repository.RoleRepository;
import com.dansmultipro.ops.repository.UserRepository;
import com.dansmultipro.ops.service.PrincipalService;
import com.dansmultipro.ops.service.impl.UserServiceImpl;
import com.dansmultipro.ops.util.EmailUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PaymentGatewayUserRepository paymentGatewayUserRepository;

    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private EmailUtil emailUtil;

    @Mock
    private PrincipalService principalService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterAdmin() {
        var userId = UUID.randomUUID();

        userService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var user = new CreatePaymentGatewayUserRequestDto();
        user.setName("Admin");
        user.setEmail("admin@test.com");
        user.setPassword("123456");
        user.setPaymentGatewayId(UUID.randomUUID().toString());

        var role = new Role();
        role.setCode(RoleCode.GATEWAY.name());

        var gateway = new PaymentGateway();
        gateway.setId(UUID.randomUUID());

        User savedUser = new User();
        savedUser.setId(UUID.fromString(userId.toString()));

        var savedGatewayUser = new PaymentGatewayUser();
        savedGatewayUser.setId(UUID.fromString(userId.toString()));

        Mockito.when(userRepository.existsByEmail(Mockito.any())).thenReturn(false);
        Mockito.when(roleRepository.findByCode(Mockito.any())).thenReturn(Optional.of(role));
        Mockito.when(paymentGatewayRepository.findById(Mockito.any())).thenReturn(Optional.of(gateway));
        Mockito.when(userRepository.save(Mockito.any())).thenReturn(savedUser);

        Mockito.when(paymentGatewayUserRepository.save(Mockito.any())).thenReturn(savedGatewayUser);

        CreateResponseDto result = userService.registerAdmin(user);

        Assertions.assertEquals(userId, result.getId());
        Assertions.assertEquals(Message.CREATE.getName(), result.getMessage());

        Mockito.verify(userRepository, Mockito.atLeast(1))
                .existsByEmail(Mockito.any());
        Mockito.verify(roleRepository, Mockito.atLeast(1))
                .findByCode(Mockito.any());
        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1))
                .findById(Mockito.any());
        Mockito.verify(userRepository, Mockito.atLeast(1))
                .save(Mockito.any());
        Mockito.verify(paymentGatewayUserRepository, Mockito.atLeast(1))
                .save(Mockito.any());
    }

    @Test
    void shouldRegisterCustomer() {
        userService.setUserRepository(userRepository);
        var roleSystem = new Role();
        roleSystem.setCode("SYSTEM");

        var system = new User();
        system.setRole(roleSystem);
        Mockito.when(userRepository.findByRoleCode("SYSTEM")).thenReturn(Optional.of(system));

        var customer = new CreateCustomerRequestDto();
        customer.setName("Budi");
        customer.setEmail("budi@test.com");
        customer.setPassword("123456");

        var roleUser = new Role();
        roleUser.setCode("CUSTOMER");

        User savedUser = new User();
        savedUser.setId(UUID.randomUUID());
        savedUser.setName("Budi");
        savedUser.setEmail("budi@test.com");
        savedUser.setActive(false);
        savedUser.setRole(roleUser);

        Mockito.when(userRepository.existsByEmail(Mockito.any())).thenReturn(false);
        Mockito.when(roleRepository.findByCode(Mockito.any())).thenReturn(Optional.of(roleUser));
        Mockito.when(userRepository.save(Mockito.any(User.class))).thenReturn(savedUser);

        CreateResponseDto result = userService.registerCustomer(customer);

        Assertions.assertEquals(savedUser.getId(), result.getId());
        Assertions.assertEquals(Message.CREATE.getName(), result.getMessage());

        Mockito.verify(userRepository, Mockito.atLeast(1))
                .existsByEmail(Mockito.any());
        Mockito.verify(roleRepository, Mockito.atLeast(1))
                .findByCode(Mockito.any());
        Mockito.verify(userRepository, Mockito.atLeast(1))
                .save(Mockito.any());

    }
}
