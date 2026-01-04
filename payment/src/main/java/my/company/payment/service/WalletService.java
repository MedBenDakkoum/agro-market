package my.company.payment.service;

import my.company.payment.model.Wallet;

import java.math.BigDecimal;
import java.util.Optional;

public interface WalletService {
    Wallet credit(String ownerUsername, BigDecimal amount);

    Optional<Wallet> getByOwnerUsername(String ownerUsername);
}
