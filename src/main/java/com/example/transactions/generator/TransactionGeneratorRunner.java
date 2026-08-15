package com.example.transactions.generator;

import com.example.transactions.api.dto.SubmitTransactionRequest;
import com.example.transactions.transaction.TransactionCommandService;
import com.example.transactions.transaction.model.TransactionChannel;
import com.example.transactions.transaction.model.TransactionType;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.generator.enabled", havingValue = "true")
public class TransactionGeneratorRunner implements ApplicationRunner {
    private final TransactionCommandService commandService;
    private final Random random = new Random();

    public TransactionGeneratorRunner(TransactionCommandService commandService) {
        this.commandService = commandService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        int tps = readInt(args, "tps", 5);
        int seconds = readInt(args, "seconds", 30);
        TransactionScenario scenario = TransactionScenario.valueOf(readString(args, "scenario", "NORMAL"));
        long sleepMillis = Math.max(1, 1_000L / tps);

        UUID accountId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        UUID duplicateId = UUID.randomUUID();
        int total = tps * seconds;

        for (int i = 0; i < total; i++) {
            commandService.submit(nextRequest(scenario, accountId, cardId, duplicateId, i));
            Thread.sleep(sleepMillis);
        }
    }

    private SubmitTransactionRequest nextRequest(TransactionScenario scenario, UUID accountId, UUID cardId, UUID duplicateId, int index) {
        UUID transactionId = scenario == TransactionScenario.DUPLICATES && index % 3 == 0 ? duplicateId : UUID.randomUUID();
        BigDecimal amount = switch (scenario) {
            case FRAUD_HIGH_SPEND -> new BigDecimal(index % 2 == 0 ? "2750.00" : "3150.00");
            case BURST -> new BigDecimal("45.00");
            default -> new BigDecimal(20 + random.nextInt(180) + ".00");
        };
        String category = scenario == TransactionScenario.FRAUD_HIGH_SPEND ? "GIFT_CARD" : "GROCERY";
        BigDecimal latitude = new BigDecimal("40.712800");
        BigDecimal longitude = new BigDecimal("-74.006000");
        if (scenario == TransactionScenario.FRAUD_IMPOSSIBLE_TRAVEL && index % 2 == 1) {
            latitude = new BigDecimal("35.676200");
            longitude = new BigDecimal("139.650300");
        }

        return new SubmitTransactionRequest(
                transactionId,
                accountId,
                cardId,
                UUID.randomUUID(),
                category,
                amount,
                Instant.now(),
                latitude,
                longitude,
                scenario == TransactionScenario.FRAUD_IMPOSSIBLE_TRAVEL && index % 2 == 1 ? "JP" : "US",
                TransactionType.PURCHASE,
                TransactionChannel.ONLINE
        );
    }

    private int readInt(ApplicationArguments args, String name, int fallback) {
        if (!args.containsOption(name)) {
            return fallback;
        }
        return Integer.parseInt(args.getOptionValues(name).get(0));
    }

    private String readString(ApplicationArguments args, String name, String fallback) {
        if (!args.containsOption(name)) {
            return fallback;
        }
        return args.getOptionValues(name).get(0);
    }
}
