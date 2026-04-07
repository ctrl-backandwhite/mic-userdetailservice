package com.backandwhite.api.dto.in;

import com.backandwhite.domain.valueobject.DocumentType;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDtoIn {

    private String firstName;

    private String lastName;

    private String nickName;

    private String email;

    @Pattern(regexp = "^\\+?[0-9]{7,20}$", message = "Invalid phone number format")
    private String phone;

    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    private DocumentType documentType;

    private String documentNumber;

    private String avatarUrl;
}
