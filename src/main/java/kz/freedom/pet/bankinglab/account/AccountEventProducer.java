package kz.freedom.pet.bankinglab.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AccountEventProducer {

    private final KafkaTemplate<String, AccountCreatedEvent> kafkaTemplate;
    private final String accountEventsTopic;

    public AccountEventProducer(
            KafkaTemplate<String, AccountCreatedEvent> kafkaTemplate,
            @Value("${banking-lab.kafka.account-events-topic}") String accountEventsTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.accountEventsTopic = accountEventsTopic;
    }

    public void publishCreated(Account account) {
        AccountCreatedEvent event = AccountCreatedEvent.from(account);
        kafkaTemplate.send(accountEventsTopic, account.id().toString(), event);
    }
}
