package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.dto.response.ProductMovementSummaryResponse;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.BankMovementService;
import com.nttdata.bankproduct.service.ProductReportService;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductReportServiceImpl implements ProductReportService {

    private final BankMovementService movementService;
    private final BankProductRepository productRepository;
    private final BankProductMapper productMapper;

    @Override
    public Single<List<ProductMovementSummaryResponse>> summarizeMovementsByProductType(
            LocalDateTime from,
            LocalDateTime to) {

        return movementService.findByCreatedAtBetween(from, to)
                .flatMapSingle(this::toMovementWithProduct)
                .toList()
                .map(this::summarize);
    }

    private Single<MovementWithProduct> toMovementWithProduct(
            BankMovement movement) {

        // Movements store productId only; the product is loaded to group the
        // bank-wide report by productType.
        return Maybe.fromPublisher(
                        productRepository.findById(movement.getProductId())
                                .map(productMapper::toDomain)
                )
                .map(product -> new MovementWithProduct(movement, product))
                .toSingle();
    }

    private List<ProductMovementSummaryResponse> summarize(
            List<MovementWithProduct> movements) {

        Map<ProductType, SummaryAccumulator> summaries =
                new EnumMap<>(ProductType.class);

        movements.forEach(item -> summaries
                .computeIfAbsent(
                        item.product().getProductType(),
                        ignored -> new SummaryAccumulator()
                )
                .accept(item.movement()));

        return summaries.entrySet()
                .stream()
                .map(entry -> entry.getValue().toResponse(entry.getKey()))
                .sorted(Comparator.comparing(response ->
                        response.productType().name()))
                .toList();
    }

    private record MovementWithProduct(
            BankMovement movement,
            BankProduct product
    ) {
    }

    private static class SummaryAccumulator {

        private long movementCount;
        private BigDecimal totalDeposits = BigDecimal.ZERO;
        private BigDecimal totalWithdrawals = BigDecimal.ZERO;
        private BigDecimal totalCreditPayments = BigDecimal.ZERO;
        private BigDecimal totalCreditCardConsumptions = BigDecimal.ZERO;
        private BigDecimal totalCommissions = BigDecimal.ZERO;

        void accept(BankMovement movement) {
            movementCount++;

            BigDecimal amount = movement.getAmount() == null
                    ? BigDecimal.ZERO
                    : movement.getAmount();

            if (movement.getMovementType() == MovementType.DEPOSIT) {
                totalDeposits = totalDeposits.add(amount);
            } else if (movement.getMovementType() == MovementType.WITHDRAWAL) {
                totalWithdrawals = totalWithdrawals.add(amount);
            } else if (movement.getMovementType() == MovementType.CREDIT_PAYMENT) {
                totalCreditPayments = totalCreditPayments.add(amount);
            } else if (movement.getMovementType()
                    == MovementType.CREDIT_CARD_CONSUMPTION) {
                totalCreditCardConsumptions =
                        totalCreditCardConsumptions.add(amount);
            } else if (movement.getMovementType() == MovementType.COMMISSION) {
                totalCommissions = totalCommissions.add(amount);
            }
        }

        ProductMovementSummaryResponse toResponse(ProductType productType) {
            return new ProductMovementSummaryResponse(
                    productType,
                    movementCount,
                    totalDeposits,
                    totalWithdrawals,
                    totalCreditPayments,
                    totalCreditCardConsumptions,
                    totalCommissions
            );
        }
    }
}
