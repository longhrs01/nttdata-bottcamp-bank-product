package com.nttdata.bankproduct.infrastructure.rest.controller;

import com.nttdata.bankproduct.dto.request.CreateBankProductRequest;
import com.nttdata.bankproduct.dto.request.TransactionPolicyRequest;
import com.nttdata.bankproduct.dto.request.UpdateBankProductRequest;
import com.nttdata.bankproduct.dto.request.BankOperationRequest;
import com.nttdata.bankproduct.dto.request.VipPolicyRequest;
import com.nttdata.bankproduct.dto.response.BankMovementResponse;
import com.nttdata.bankproduct.dto.response.BankProductResponse;
import com.nttdata.bankproduct.dto.response.ProductBalanceResponse;
import com.nttdata.bankproduct.dto.response.ProductMovementSummaryResponse;
import com.nttdata.bankproduct.dto.response.TransactionPolicyResponse;
import com.nttdata.bankproduct.dto.response.VipPolicyResponse;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.InvalidOperationException;
import com.nttdata.bankproduct.exception.ProductNotFoundException;
import com.nttdata.bankproduct.infrastructure.rest.mapper.BankMovementDtoMapper;
import com.nttdata.bankproduct.infrastructure.rest.mapper.BankProductDtoMapper;
import com.nttdata.bankproduct.service.BankMovementService;
import com.nttdata.bankproduct.service.BankOperationService;
import com.nttdata.bankproduct.service.ProductPolicyService;
import com.nttdata.bankproduct.service.ProductReportService;
import com.nttdata.bankproduct.service.impl.BankProductServiceImpl;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class BankProductController {

    private final BankProductServiceImpl service;
    private final BankOperationService operationService;
    private final BankMovementService movementService;
    private final ProductPolicyService policyService;
    private final ProductReportService reportService;
    private final BankProductDtoMapper mapper;
    private final BankMovementDtoMapper movementMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<BankProductResponse> create(
            @Valid @RequestBody CreateBankProductRequest request) {

        return service.create(mapper.toDomain(request))
                .map(mapper::toResponse);
    }

    @GetMapping("/{id}")
    public Maybe<BankProductResponse> findById(
            @PathVariable String id) {

        return service.findById(id)
                .map(mapper::toResponse);
    }

    @GetMapping
    public Flowable<BankProductResponse> findAll() {
        return service.findAll()
                .map(mapper::toResponse);
    }

    @GetMapping("/client/{clientId}")
    public Flowable<BankProductResponse> findByClientId(
            @PathVariable String clientId) {

        return service.findByClientId(clientId)
                .map(mapper::toResponse);
    }

    @PutMapping("/{id}")
    public Single<BankProductResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateBankProductRequest request) {

        return service.update(id, mapper.toDomain(request))
                .map(mapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Completable delete(@PathVariable String id) {
        return service.delete(id);
    }

    @PostMapping("/{id}/deposits")
    public Single<BankMovementResponse> deposit(
            @PathVariable String id,
            @Valid @RequestBody BankOperationRequest request) {

        return operationService.deposit(id, request.amount())
                .map(movementMapper::toResponse);
    }

    @PostMapping("/{id}/withdrawals")
    public Single<BankMovementResponse> withdraw(
            @PathVariable String id,
            @Valid @RequestBody BankOperationRequest request) {

        return operationService.withdraw(id, request.amount())
                .map(movementMapper::toResponse);
    }

    @PostMapping("/{id}/credit-payments")
    public Single<BankMovementResponse> payCredit(
            @PathVariable String id,
            @Valid @RequestBody BankOperationRequest request) {

        return operationService.payCredit(id, request.amount())
                .map(movementMapper::toResponse);
    }

    @PostMapping("/{id}/credit-card-consumptions")
    public Single<BankMovementResponse> consumeCreditCard(
            @PathVariable String id,
            @Valid @RequestBody BankOperationRequest request) {

        return operationService.consumeCreditCard(id, request.amount())
                .map(movementMapper::toResponse);
    }

    @GetMapping("/{id}/balance")
    public Single<ProductBalanceResponse> getBalance(
            @PathVariable String id) {

        return service.findById(id)
                .switchIfEmpty(Single.error(new ProductNotFoundException(id)))
                .map(product -> new ProductBalanceResponse(
                        product.getId(),
                        product.getBalance(),
                        getAvailableBalance(
                                product.getProductType(),
                                product.getBalance(),
                                product.getCreditLimit()
                        )
                ));
    }

    @GetMapping("/{id}/movements")
    public Flowable<BankMovementResponse> findMovements(
            @PathVariable String id) {

        return movementService.findByProductId(id)
                .map(movementMapper::toResponse);
    }

    @PutMapping("/transaction-policy")
    public Single<TransactionPolicyResponse> configureTransactionPolicy(
            @Valid @RequestBody TransactionPolicyRequest request) {

        return policyService.configureTransactionPolicy(
                        request.freeTransactionLimit(),
                        request.commissionAmount()
                )
                .map(policy -> new TransactionPolicyResponse(
                        policy.getFreeTransactionLimit(),
                        policy.getCommissionAmount()
                ));
    }

    @PutMapping("/vip-policy")
    public Single<VipPolicyResponse> configureVipPolicy(
            @Valid @RequestBody VipPolicyRequest request) {

        return policyService.configureVipPolicy(
                        request.minimumAverageDailyBalance()
                )
                .map(policy -> new VipPolicyResponse(
                        policy.getVipMinimumAverageDailyBalance()
                ));
    }

    @GetMapping("/reports/summary")
    public Single<List<ProductMovementSummaryResponse>> summarizeMovements(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {

        return reportService.summarizeMovementsByProductType(from, to);
    }

    @GetMapping("/{id}/credit-card/movements/latest")
    public Flowable<BankMovementResponse> findLatestCreditCardMovements(
            @PathVariable String id) {

        return service.findById(id)
                .switchIfEmpty(Single.error(new ProductNotFoundException(id)))
                .flatMapPublisher(product -> {
                    if (!isCreditCard(product.getProductType())) {
                        return Flowable.error(
                                new InvalidOperationException(
                                        "Latest credit card movements are only available for credit cards"
                                )
                        );
                    }

                    return movementService.findLatest10ByProductId(id)
                            .map(movementMapper::toResponse);
                });
    }

    private java.math.BigDecimal getAvailableBalance(
            ProductType productType,
            java.math.BigDecimal balance,
            java.math.BigDecimal creditLimit) {

        java.math.BigDecimal currentBalance =
                balance == null ? java.math.BigDecimal.ZERO : balance;

        if (productType == ProductType.PERSONAL_CREDIT_CARD
                || productType == ProductType.BUSINESS_CREDIT_CARD) {

            java.math.BigDecimal currentLimit =
                    creditLimit == null
                            ? java.math.BigDecimal.ZERO
                            : creditLimit;

            return currentLimit.subtract(currentBalance);
        }

        return currentBalance;
    }

    private boolean isCreditCard(ProductType productType) {
        return productType == ProductType.PERSONAL_CREDIT_CARD
                || productType == ProductType.BUSINESS_CREDIT_CARD;
    }
}
