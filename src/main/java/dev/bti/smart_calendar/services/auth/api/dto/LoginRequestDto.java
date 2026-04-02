package dev.bti.smart_calendar.services.auth.api.dto;

import dev.bti.smart_calendar.common.constants.CredentialType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {
    private String credential;
    private String password;
    private CredentialType credentialType;
    private String deviceId;
}