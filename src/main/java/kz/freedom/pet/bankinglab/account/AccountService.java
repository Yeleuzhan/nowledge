package kz.freedom.pet.bankinglab.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();
    private final AccountEventProducer accountEventProducer;

    public AccountService(AccountEventProducer accountEventProducer) {
        this.accountEventProducer = accountEventProducer;
    }

    public List<AccountResponse> findAll() {
        return accounts.values().stream()
                .sorted(Comparator.comparing(Account::createdAt))
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse findById(UUID id) {
        Account account = accounts.get(id);
        if (account == null) {
            throw new AccountNotFoundException(id);
        }
        return AccountResponse.from(account);
    }

    public AccountResponse create(CreateAccountRequest request) {
        Account account = new Account(
                UUID.randomUUID(),
                request.ownerName(),
                request.iban(),
                BigDecimal.ZERO,
                Instant.now()
        );
        accounts.put(account.id(), account);
        accountEventProducer.publishCreated(account);
        return AccountResponse.from(account);
    }
}
