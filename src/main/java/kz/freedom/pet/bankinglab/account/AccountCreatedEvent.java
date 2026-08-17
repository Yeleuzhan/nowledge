package kz.freedom.pet.bankinglab.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountCreatedEvent(
        UUID accountId,
        String ownerName,
        String iban,
        BigDecimal balance,
        Instant createdAt
) {

    public static AccountCreatedEvent from(Account account) {
        return new AccountCreatedEvent(
                account.id(),
                account.ownerName(),
                account.iban(),
                account.balance(),
                account.createdAt()
        );
    }
}
