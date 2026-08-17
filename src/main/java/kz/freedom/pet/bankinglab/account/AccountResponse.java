package kz.freedom.pet.bankinglab.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String ownerName,
        String iban,
        BigDecimal balance,
        Instant createdAt
) {
    static AccountResponse from(Account account) {
        return new AccountResponse(
                account.id(),
                account.ownerName(),
                account.iban(),
                account.balance(),
                account.createdAt()
        );
    }
}
