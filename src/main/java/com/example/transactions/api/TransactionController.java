package com.example.transactions.api;

import com.example.transactions.api.dto.FraudDecisionResponse;
import com.example.transactions.api.dto.SubmitTransactionRequest;
import com.example.transactions.api.dto.TransactionResponse;
import com.example.transactions.api.dto.TransactionSubmittedResponse;
import com.example.transactions.fraud.FraudDecisionService;
import com.example.transactions.transaction.TransactionCommandService;
import com.example.transactions.transaction.TransactionQueryService;
import com.example.transactions.transaction.model.TransactionStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {
    private final TransactionCommandService commandService;
    private final TransactionQueryService queryService;
    private final FraudDecisionService fraudDecisionService;

    public TransactionController(TransactionCommandService commandService,
                                 TransactionQueryService queryService,
                                 FraudDecisionService fraudDecisionService) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.fraudDecisionService = fraudDecisionService;
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionSubmittedResponse submit(@Valid @RequestBody SubmitTransactionRequest request) {
        UUID transactionId = commandService.submit(request);
        return new TransactionSubmittedResponse(transactionId, TransactionStatus.RECEIVED);
    }

    @GetMapping("/transactions/{id}")
    public TransactionResponse getTransaction(@PathVariable UUID id) {
        return TransactionResponse.from(queryService.get(id));
    }

    @GetMapping("/transactions/{id}/decision")
    public FraudDecisionResponse getDecision(@PathVariable UUID id) {
        return FraudDecisionResponse.from(fraudDecisionService.getByTransactionId(id));
    }

    @GetMapping("/accounts/{id}/transactions")
    public List<TransactionResponse> getAccountTransactions(@PathVariable UUID id) {
        return queryService.getAccountTransactions(id).stream().map(TransactionResponse::from).toList();
    }
}
