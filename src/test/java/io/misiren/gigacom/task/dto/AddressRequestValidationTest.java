package io.misiren.gigacom.task.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AddressRequestValidationTest {

    private final Validator validator;

    AddressRequestValidationTest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    @Test
    void blankAddressIsInvalid() {
        assertThat(validator.validate(new AddressRequest("   "))).isNotEmpty();
    }

    @Test
    void nonBlankAddressIsValid() {
        assertThat(validator.validate(new AddressRequest("Москва, Кремль"))).isEmpty();
    }
}
