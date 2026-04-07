package com.backandwhite.api.dto.in;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncIdentityDtoIn {

    private String firstName;

    private String lastName;

    private String nickName;

    private String email;
}
