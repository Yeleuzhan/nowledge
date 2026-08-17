package kz.freedom.pet.bankinglab.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Account(
        UUID id,
        String ownerName,
        String iban,
        BigDecimal balance,
        Instant createdAt
) {
}
