package org.juno.core.infrastructure.persistence.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

import java.util.UUID;

@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {
	boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);
}
