package kz.freedom.pet.bankinglab.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank
        @Size(max = 120)
        String ownerName,

        @NotBlank
        @Size(max = 34)
        String iban
) {
}
