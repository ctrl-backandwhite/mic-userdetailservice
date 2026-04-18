package com.backandwhite.api.dto.out;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDtoOut {

    private String id;
    private String userId;
    private String productId;
    private Instant createdAt;
}
