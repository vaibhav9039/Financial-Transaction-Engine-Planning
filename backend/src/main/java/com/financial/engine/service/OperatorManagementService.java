package com.financial.engine.service;

import com.financial.engine.domain.Role;
import com.financial.engine.domain.User;
import com.financial.engine.dto.OperatorDto;
import com.financial.engine.dto.OperatorRequestDto;
import com.financial.engine.exception.AccountNotFoundException;
import com.financial.engine.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OperatorManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<OperatorDto> getAllOperators() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OperatorDto createOperator(OperatorRequestDto req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + req.getUsername());
        }

        User operator = User.builder()
                .username(req.getUsername())
                .email(req.getEmail() != null ? req.getEmail() : req.getUsername() + "@financialengine.com")
                .password(passwordEncoder.encode(req.getPassword() != null ? req.getPassword() : "Operator@123456"))
                .role(req.getRole() != null ? req.getRole() : Role.OPERATOR)
                .region(req.getRegion() != null ? req.getRegion().toUpperCase() : "GLOBAL")
                .permissions(req.getPermissions() != null ? req.getPermissions() : "EXECUTE_TRANSFERS,VIEW_REPORTS")
                .enabled(req.getEnabled() != null ? req.getEnabled() : true)
                .build();

        User saved = userRepository.save(operator);
        log.info("Superadmin created operator '{}' assigned to region '{}' with permissions '{}'",
                saved.getUsername(), saved.getRegion(), saved.getPermissions());
        return mapToDto(saved);
    }

    @Transactional
    public OperatorDto updateOperator(UUID id, OperatorRequestDto req) {
        User operator = userRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Operator not found with ID: " + id));

        if (req.getRegion() != null) {
            operator.setRegion(req.getRegion().toUpperCase());
        }
        if (req.getPermissions() != null) {
            operator.setPermissions(req.getPermissions());
        }
        if (req.getRole() != null) {
            operator.setRole(req.getRole());
        }
        if (req.getEnabled() != null) {
            operator.setEnabled(req.getEnabled());
        }
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            operator.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        User updated = userRepository.save(operator);
        log.info("Superadmin updated operator '{}' [Region: {}, Active: {}]", updated.getUsername(), updated.getRegion(), updated.isEnabled());
        return mapToDto(updated);
    }

    @Transactional
    public void deleteOperator(UUID id) {
        User operator = userRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Operator not found with ID: " + id));
        operator.setEnabled(false); // Soft disable
        userRepository.save(operator);
        log.info("Superadmin disabled operator '{}'", operator.getUsername());
    }

    public OperatorDto mapToDto(User user) {
        return OperatorDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .region(user.getRegion())
                .permissions(user.getPermissions())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
