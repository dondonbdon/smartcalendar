package dev.bti.smart_calendar.common.dto;

import dev.bti.smart_calendar.common.constants.CredentialType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Credential {

    private String credential;
    private CredentialType credentialType;

    public static Credential of(String credential) {
        CredentialType type;
        if (credential.contains("@")) {
            type = CredentialType.EMAIL;
        } else if (credential.matches("[a-zA-Z0-9]{16}")) {
            type = CredentialType.UID;
        } else {
            type = CredentialType.PHONE;
        }
        return Credential.builder()
                .credential(credential)
                .credentialType(type)
                .build();
    }
}