package com.financial.engine.dto;

import com.financial.engine.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperatorDto {
    private UUID id;
    private String username;
    private String email;
    private Role role;
    private String region;
    private String permissions;
    private boolean enabled;
    private OffsetDateTime createdAt;
}
