package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.ProductPolicy;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.InvalidOperationException;
import com.nttdata.bankproduct.exception.ProductNotFoundException;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankMovementRepository;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.BankMovementService;
import com.nttdata.bankproduct.service.BankOperationService;
import com.nttdata.bankproduct.service.ProductPolicyService;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BankOperationServiceImpl implements BankOperationService {

    private final BankProductRepository productRepository;
    private final BankMovementRepository movementRepository;
    private final BankProductMapper productMapper;
    private final BankMovementService movementService;
    private final ProductPolicyService policyService;

    private static final long FIXED_TERM_MINIMUM_AGE_DAYS = 360;

    @Override
    public Single<BankMovement> deposit(
            String productId,
            BigDecimal amount) {

        return findProduct(productId)
                .flatMap(product -> {
                    validateDeposit(product);

                    return calculateMovementCommission(product)
                            .flatMap(commission -> {
                                BigDecimal currentBalance =
                                        defaultAmount(product.getBalance());

                                product.setBalance(
                                        currentBalance.add(amount)
                                                .subtract(commission)
                                );

                                return saveProduct(product)
                                        .flatMap(savedProduct ->
                                                saveMainAndCommissionMovements(
                                                        savedProduct,
                                                        MovementType.DEPOSIT,
                                                        amount,
                                                        commission
                                                )
                                        );
                            });
                });
    }

    @Override
    public Single<BankMovement> withdraw(
            String productId,
            BigDecimal amount) {

        return findProduct(productId)
                .flatMap(product -> {
                    validateWithdrawal(product, amount);

                    return calculateMovementCommission(product)
                            .flatMap(commission -> {
                                BigDecimal currentBalance =
                                        defaultAmount(product.getBalance());

                                BigDecimal totalDebit = amount.add(commission);

                                if (currentBalance.compareTo(totalDebit) < 0) {
                                    return Single.error(
                                            new InvalidOperationException(
                                                    "Insufficient balance for withdrawal and commission"
                                            )
                                    );
                                }

                                product.setBalance(
                                        currentBalance.subtract(totalDebit)
                                );

                                return saveProduct(product)
                                        .flatMap(savedProduct ->
                                                saveMainAndCommissionMovements(
                                                        savedProduct,
                                                        MovementType.WITHDRAWAL,
                                                        amount,
                                                        commission
                                                )
                                        );
                            });
                });
    }

    @Override
    public Single<BankMovement> payCredit(
            String productId,
            BigDecimal amount) {

        return findProduct(productId)
                .flatMap(product -> {
                    validateCreditPayment(product, amount);

                    BigDecimal currentDebt =
                            defaultAmount(product.getBalance());

                    product.setBalance(currentDebt.subtract(amount));

                    return saveProduct(product)
                            .flatMap(savedProduct ->
                                    movementService.save(
                                            buildMovement(
                                                    savedProduct,
                                                    MovementType.CREDIT_PAYMENT,
                                                    amount
                                            )
                                    )
                            );
                });
    }

    @Override
    public Single<BankMovement> consumeCreditCard(
            String productId,
            BigDecimal amount) {

        return findProduct(productId)
                .flatMap(product -> {
                    validateCreditCardConsumption(product, amount);

                    BigDecimal currentDebt =
                            defaultAmount(product.getBalance());

                    product.setBalance(currentDebt.add(amount));

                    return saveProduct(product)
                            .flatMap(savedProduct ->
                                    movementService.save(
                                            buildMovement(
                                                    savedProduct,
                                                    MovementType.CREDIT_CARD_CONSUMPTION,
                                                    amount
                                            )
                                    )
                            );
                });
    }

    private Single<BankProduct> findProduct(String productId) {
        return Maybe.fromPublisher(
                        productRepository.findById(productId)
                                .map(productMapper::toDomain)
                )
                .switchIfEmpty(
                        Single.error(
                                new ProductNotFoundException(productId)
                        )
                );
    }

    private Single<BankProduct> saveProduct(BankProduct product) {
        return Single.fromPublisher(
                productRepository.save(
                                productMapper.toDocument(product)
                        )
                        .map(productMapper::toDomain)
        );
    }

    private void validateDeposit(BankProduct product) {
        validateActive(product);

        if (!isBankAccount(product.getProductType())) {
            throw new InvalidOperationException(
                    "Deposits are only allowed for bank accounts"
            );
        }
    }

    private void validateWithdrawal(
            BankProduct product,
            BigDecimal amount) {

        validateActive(product);

        if (!isBankAccount(product.getProductType())) {
            throw new InvalidOperationException(
                    "Withdrawals are only allowed for bank accounts"
            );
        }

        BigDecimal currentBalance = defaultAmount(product.getBalance());

        if (currentBalance.compareTo(amount) < 0) {
            throw new InvalidOperationException(
                    "Insufficient balance for withdrawal"
            );
        }
    }

    private Single<BigDecimal> calculateMovementCommission(BankProduct product) {

        if (product.getProductType() == ProductType.FIXED_TERM_ACCOUNT) {
            return validateFixedTermAccountAge(product)
                    .andThen(calculateGlobalAccountMovementCommission(product));
        }

        return calculateGlobalAccountMovementCommission(product);
    }

    private io.reactivex.rxjava3.core.Completable validateFixedTermAccountAge(
            BankProduct product) {

        if (product.getCreatedAt() == null) {
            return io.reactivex.rxjava3.core.Completable.error(
                    new InvalidOperationException(
                            "Fixed term account creation date is required"
                    )
            );
        }

        long accountAgeDays = ChronoUnit.DAYS.between(
                product.getCreatedAt().toLocalDate(),
                LocalDate.now()
        );

        if (accountAgeDays < FIXED_TERM_MINIMUM_AGE_DAYS) {
            return io.reactivex.rxjava3.core.Completable.error(
                    new InvalidOperationException(
                            "Fixed term accounts only allow movements after "
                                    + FIXED_TERM_MINIMUM_AGE_DAYS
                                    + " days"
                    )
            );
        }

        return io.reactivex.rxjava3.core.Completable.complete();
    }

    private Single<BigDecimal> calculateGlobalAccountMovementCommission(
            BankProduct product) {

        // The free transaction counter is monthly and resets at the start of
        // each calendar month.
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = today.plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay();

        return policyService.getRequiredTransactionPolicy()
                .flatMap(policy ->
                        countMonthlyAccountMovements(product, start, end)
                                .map(count -> commissionFor(policy, count))
                );
    }

    private Single<Long> countMonthlyAccountMovements(
            BankProduct product,
            LocalDateTime start,
            LocalDateTime end) {

        return Single.fromPublisher(
                movementRepository.countByProductIdAndMovementTypeInAndCreatedAtBetween(
                        product.getId(),
                        List.of(
                                MovementType.DEPOSIT,
                                MovementType.WITHDRAWAL
                        ),
                        start,
                        end
                )
        );
    }

    private BigDecimal commissionFor(ProductPolicy policy, Long movementCount) {
        // The current operation is still pending, so reaching the configured
        // limit means this operation is the first billable one.
        if (movementCount >= policy.getFreeTransactionLimit()) {
            return policy.getCommissionAmount();
        }

        return BigDecimal.ZERO;
    }

    private void validateCreditPayment(
            BankProduct product,
            BigDecimal amount) {

        validateActive(product);

        if (!isCreditProduct(product.getProductType())) {
            throw new InvalidOperationException(
                    "Payments are only allowed for credit products"
            );
        }

        BigDecimal currentDebt = defaultAmount(product.getBalance());

        if (currentDebt.compareTo(amount) < 0) {
            throw new InvalidOperationException(
                    "Payment amount cannot exceed current debt"
            );
        }
    }

    private void validateCreditCardConsumption(
            BankProduct product,
            BigDecimal amount) {

        validateActive(product);

        if (!isCreditCard(product.getProductType())) {
            throw new InvalidOperationException(
                    "Consumptions are only allowed for credit cards"
            );
        }

        BigDecimal currentDebt = defaultAmount(product.getBalance());
        BigDecimal creditLimit = defaultAmount(product.getCreditLimit());

        if (currentDebt.add(amount).compareTo(creditLimit) > 0) {
            throw new InvalidOperationException(
                    "Credit card consumption exceeds credit limit"
            );
        }
    }

    private void validateActive(BankProduct product) {
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new InvalidOperationException(
                    "Cannot operate with an inactive product"
            );
        }
    }

    private boolean isBankAccount(ProductType type) {
        return type == ProductType.SAVINGS_ACCOUNT
                || type == ProductType.CURRENT_ACCOUNT
                || type == ProductType.FIXED_TERM_ACCOUNT;
    }

    private boolean isCreditProduct(ProductType type) {
        return type == ProductType.PERSONAL_CREDIT
                || type == ProductType.BUSINESS_CREDIT
                || type == ProductType.PERSONAL_CREDIT_CARD
                || type == ProductType.BUSINESS_CREDIT_CARD;
    }

    private boolean isCreditCard(ProductType type) {
        return type == ProductType.PERSONAL_CREDIT_CARD
                || type == ProductType.BUSINESS_CREDIT_CARD;
    }

    private BankMovement buildMovement(
            BankProduct product,
            MovementType movementType,
            BigDecimal amount) {

        return new BankMovement(
                null,
                product.getId(),
                movementType,
                amount,
                product.getBalance(),
                LocalDateTime.now()
        );
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private Single<BankMovement> saveMainAndCommissionMovements(
            BankProduct product,
            MovementType movementType,
            BigDecimal amount,
            BigDecimal commission) {

        BankMovement mainMovement = buildMovement(
                product,
                movementType,
                amount
        );

        if (commission.compareTo(BigDecimal.ZERO) <= 0) {
            return movementService.save(mainMovement);
        }

        // Keep the requested operation and its commission as separate movements
        // so account history and reports can explain the balance change.
        return movementService.save(mainMovement)
                .flatMap(savedMainMovement ->
                        movementService.save(
                                        buildMovement(
                                                product,
                                                MovementType.COMMISSION,
                                                commission
                                        )
                                )
                                .map(ignored -> savedMainMovement)
                );
    }
}
