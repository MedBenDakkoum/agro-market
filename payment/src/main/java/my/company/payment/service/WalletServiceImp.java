package my.company.payment.service;

import my.company.payment.model.Wallet;
import my.company.payment.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class WalletServiceImp implements WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Override
    @Transactional
    public Wallet credit(String ownerUsername, BigDecimal amount) {
        if (ownerUsername == null || ownerUsername.isBlank()) {
            throw new IllegalArgumentException("Owner username is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Wallet wallet = walletRepository.findByOwnerUsernameForUpdate(ownerUsername)
                .orElseGet(() -> {
                    Wallet w = new Wallet();
                    w.setOwnerUsername(ownerUsername);
                    w.setBalance(BigDecimal.ZERO);
                    return walletRepository.save(w);
                });

        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    @Override
    public Optional<Wallet> getByOwnerUsername(String ownerUsername) {
        return walletRepository.findByOwnerUsername(ownerUsername);
    }
}
