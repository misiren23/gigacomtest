package io.misiren.gigacom.task.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank(message = "address must not be blank") String address
) {
}
