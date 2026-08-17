package kz.freedom.pet.bankinglab.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "banking-lab.kafka.local-consumer-enabled", havingValue = "true")
public class AccountEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AccountEventConsumer.class);

    @KafkaListener(
            topics = "${banking-lab.kafka.account-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(AccountCreatedEvent event) {
        log.info(
                "Consumed Kafka event accountId={}, ownerName={}, iban={}",
                event.accountId(),
                event.ownerName(),
                event.iban()
        );
    }
}
