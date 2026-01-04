package my.company.payment.repository;

import jakarta.persistence.LockModeType;
import my.company.payment.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByOwnerUsername(String ownerUsername);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.ownerUsername = :owner")
    Optional<Wallet> findByOwnerUsernameForUpdate(@Param("owner") String ownerUsername);
}
