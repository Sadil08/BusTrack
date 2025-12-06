package com.busapp.backend.controller;

import com.busapp.backend.dto.*;
import com.busapp.backend.entity.Transaction;
import com.busapp.backend.entity.Wallet;
import com.busapp.backend.repository.TransactionRepository;
import com.busapp.backend.security.JwtUtil;
import com.busapp.backend.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Get current user's wallet
     */
    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        Wallet wallet = walletService.getWalletByUserId(userId);

        WalletResponse response = new WalletResponse(
                wallet.getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getStatus().toString(),
                wallet.getUser().getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Top up wallet
     */
    @PostMapping("/topup")
    public ResponseEntity<Map<String, Object>> topUp(@RequestBody TopUpRequest request,
            HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);

        Transaction transaction = walletService.topUp(
                userId,
                request.getAmount(),
                request.getPaymentGatewayTxnId());

        Wallet wallet = walletService.getWalletByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("transaction", mapTransactionToResponse(transaction));
        response.put("wallet", Map.of("balance", wallet.getBalance()));

        return ResponseEntity.ok(response);
    }

    /**
     * Get transaction history
     */
    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);
        Pageable pageable = PageRequest.of(page, size);

        Page<Transaction> transactions = transactionRepository.findByWalletUserIdOrderByCreatedAtDesc(userId, pageable);
        Page<TransactionResponse> response = transactions.map(this::mapTransactionToResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get transaction by ID
     */
    @GetMapping("/transactions/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Verify transaction belongs to user
        if (!transaction.getWallet().getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(mapTransactionToResponse(transaction));
    }

    // Helper methods
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("User not authenticated");
    }

    private TransactionResponse mapTransactionToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType().toString(),
                transaction.getCategory().toString(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getReferenceId(),
                transaction.getStatus().toString(),
                transaction.getCreatedAt());
    }
}
