package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.config.RabbitConfig;
import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.user.*;
import com.dansmultipro.ops.exception.*;
import com.dansmultipro.ops.model.PaymentGatewayUser;
import com.dansmultipro.ops.model.User;
import com.dansmultipro.ops.pojo.VerifyMailPojo;
import com.dansmultipro.ops.repository.PaymentGatewayRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.repository.RoleRepository;
import com.dansmultipro.ops.repository.UserRepository;
import com.dansmultipro.ops.service.UserService;
import com.dansmultipro.ops.util.EmailUtil;
import com.dansmultipro.ops.util.RandomCodeUtil;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl extends BaseService implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PaymentGatewayUserRepository paymentGatewayUserRepository;
    private final PaymentGatewayRepository paymentGatewayRepository;
    private final PasswordEncoder passwordEncoder;
    private final RabbitTemplate rabbitTemplate;
    private final EmailUtil emailUtil;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PaymentGatewayUserRepository paymentGatewayUserRepository, PaymentGatewayRepository paymentGatewayRepository, PasswordEncoder passwordEncoder, RabbitTemplate rabbitTemplate, EmailUtil emailUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.paymentGatewayUserRepository = paymentGatewayUserRepository;
        this.paymentGatewayRepository = paymentGatewayRepository;
        this.passwordEncoder = passwordEncoder;
        this.rabbitTemplate = rabbitTemplate;
        this.emailUtil = emailUtil;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CreateResponseDto registerAdmin(CreatePaymentGatewayUserRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateDataException("Email already registered");
        }

        var role = roleRepository.findByCode(RoleCode.GATEWAY.name())
                .orElseThrow(() -> new NotFoundException("Payment gateway admin not found"));

        var gateway = paymentGatewayRepository.findById(UUID.fromString(request.getPaymentGatewayId()))
                .orElseThrow(() -> new NotFoundException("Payment gateway not found"));

        User admin = new User();
        admin.setName(request.getName());
        admin.setEmail(request.getEmail());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(role);
        admin.setActive(true);

        prepareCreate(admin);
        userRepository.save(admin);

        PaymentGatewayUser gatewayUser = new PaymentGatewayUser();
        gatewayUser.setAdmin(admin);
        gatewayUser.setPaymentGateway(gateway);
        prepareCreate(gatewayUser);
        PaymentGatewayUser adminSaved = paymentGatewayUserRepository.save(gatewayUser);
        return new CreateResponseDto(adminSaved.getId(),Message.CREATE.getName());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CreateResponseDto registerCustomer(CreateCustomerRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateDataException("Email already registered");
        }

        var role = roleRepository.findByCode(RoleCode.CUSTOMER.name())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        User customer = new User();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setRole(role);
        customer.setActive(false);
        customer.setVerificationCode(RandomCodeUtil.generate(5));

        prepareRegister(customer);
        User savedUser = userRepository.save(customer);

        sendEmailVerify(customer,
                RabbitConfig.EMAIL_EX_REG,
                RabbitConfig.EMAIL_ROUTING_KEY_REG);
        return new CreateResponseDto(savedUser.getId(), Message.CREATE.getName());
    }

    private void sendEmailVerify(User user, String exchange, String key){
        String url = "http://localhost:8081/users/verify"
                + "?email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8)
                + "&code=" + user.getVerificationCode();
        VerifyMailPojo verifyMailPojo = new VerifyMailPojo(user, url);
        rabbitTemplate.convertAndSend(exchange, key, verifyMailPojo);
    }

    @RabbitListener(queues = RabbitConfig.EMAIL_QUEUE_REG)
    public void receiveEmailVerify(VerifyMailPojo request){
        emailUtil.sendActivationEmail(request.getUser(), request.getLinkCode());
    }

    @Override
    public CommonResponseDto verify(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        if (user.isActive()){
            throw new UserIsActiveException("User already active");
        }

        if (!user.getVerificationCode().equals(code)){
            throw new InvalidCodeException("Invalid verification code");
        }

        user.setActive(true);
        prepareVerify(user);
        userRepository.save(user);
        return new CommonResponseDto("Verification success");
    }

    @Override
    public PaginationResponseDto<UserResponseDto> getAllUser(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(pageable);

        List<User> users = userPage.getContent();

        List<UserResponseDto> responseDtoList = new ArrayList<>();
        for (User user : users){
            UserResponseDto dto = new UserResponseDto(user.getId(), user.getName(),
                    user.getEmail(), user.getVersion());
            responseDtoList.add(dto);
        }

        PaginationResponseDto<UserResponseDto> paginationResponseDto =
                new PaginationResponseDto<>(responseDtoList, page, size, userPage.getTotalElements());
        return paginationResponseDto;
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public UpdateResponseDto updateUser(UpdateUserRequestDto request) {
        var principalId = principalService.getPrincipal().getId();
        User user = userRepository.findById(principalId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new RuntimeException("Name cannot be blank");
            }
            user.setName(request.getName());
        }

        if (request.getEmail() != null) {
            boolean emailExists = userRepository.existsByEmail(request.getEmail());
            boolean isSameEmail = user.getEmail().equals(request.getEmail());

            if (emailExists && !isSameEmail) {
                throw new DuplicateDataException("Email already registered");
            }
            user.setEmail(request.getEmail());
        }

        if (!user.getVersion().equals(request.getVersion())) {
            throw new DataIntegrationException("Request version does not match current data version");
        }

        prepareUpdate(user);
        userRepository.save(user);

        return new UpdateResponseDto(user.getVersion(), Message.UPDATE.getName());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public UpdateResponseDto changePassword(ChangePasswordRequestDto request) {
        var principalId = principalService.getPrincipal().getId();

        User user = userRepository.findById(principalId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            throw new RuntimeException("New password cannot be blank");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        prepareUpdate(user);
        userRepository.saveAndFlush(user);

        return new UpdateResponseDto(user.getVersion(), Message.UPDATE.getName());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CommonResponseDto deleteUser(String id) {
        var principalId = principalService.getPrincipal().getId();

        if (!id.equals(principalId.toString())){
            User login = userRepository.findById(principalId)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            if (!login.getRole().getCode().equals(RoleCode.SA.name())){
                throw new DataIntegrationException("Account logged in out has authority to delete");
            }
        }
        User user = userRepository.findById(principalId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        user.setActive(false);
        prepareUpdate(user);
        userRepository.save(user);

        return new CommonResponseDto(Message.DELETE.getName());
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var userDb = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));
        return new org.springframework.security.core.userdetails.User(email,
                userDb.getPassword(), new ArrayList<>());
    }
}
