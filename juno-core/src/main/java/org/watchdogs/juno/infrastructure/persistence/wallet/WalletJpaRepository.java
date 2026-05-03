package org.watchdogs.juno.infrastructure.persistence.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.enums.wallet.Currency;
import org.watchdogs.juno.domain.enums.wallet.WalletType;

import java.util.UUID;

@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {
	boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);
}
