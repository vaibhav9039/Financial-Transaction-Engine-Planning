package com.financial.engine.dto;

import com.financial.engine.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperatorRequestDto {
    private String username;
    private String email;
    private String password;
    private Role role; // OPERATOR or AUDITOR
    private String region; // US-EAST, EU-WEST, APAC-INDIA, GLOBAL
    private String permissions; // EXECUTE_TRANSFERS,RESERVE_FUNDS,OVERRIDE_RISK,MANAGE_ACCOUNTS,VIEW_REPORTS
    private Boolean enabled;
}
