package kz.freedom.pet.bankinglab.common;

import java.time.Instant;

public record ApiError(
        String code,
        String message,
        Instant timestamp
) {
}
