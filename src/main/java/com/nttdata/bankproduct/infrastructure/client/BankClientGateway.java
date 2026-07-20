package com.nttdata.bankproduct.infrastructure.client;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.infrastructure.client.dto.ClientResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.reactivex.rxjava3.core.Single;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class BankClientGateway implements ClientGateway {

    private final WebClient webClient;
    private final CircuitBreaker circuitBreaker;
    private final Duration timeoutDuration;

    public BankClientGateway(
            WebClient.Builder webClientBuilder,
            @Value("${bank.client.base-url}") String baseUrl,
            @Value("${bank.client.timeout-duration:2s}") Duration timeoutDuration,
            @Qualifier("clientServiceCircuitBreaker")
            CircuitBreaker circuitBreaker) {

        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
        this.circuitBreaker = circuitBreaker;
        this.timeoutDuration = timeoutDuration;
    }

    @Override
    public Single<ClientType> findClientTypeById(String clientId) {
        return Single.defer(() -> {
            if (!circuitBreaker.tryAcquirePermission()) {
                return Single.error(
                        new BusinessException("Client service is unavailable")
                );
            }

            long startedAt = System.nanoTime();

            return Single.fromPublisher(
                            webClient.get()
                                    .uri("/api/v1/clients/{id}", clientId)
                                    .retrieve()
                                    .onStatus(
                                            HttpStatusCode::is4xxClientError,
                                            response -> response.bodyToMono(String.class)
                                                    .map(body -> new BusinessException(
                                                            "Client does not exist or is inactive: "
                                                                    + clientId
                                                    ))
                                    )
                                    .onStatus(
                                            HttpStatusCode::is5xxServerError,
                                            response -> response.bodyToMono(String.class)
                                                    .map(body -> new BusinessException(
                                                            "Client service is unavailable"
                                                    ))
                                    )
                                    .bodyToMono(ClientResponse.class)
                                    .map(ClientResponse::clientType)
                    )
                    .timeout(timeoutDuration.toMillis(), TimeUnit.MILLISECONDS)
                    .doOnSuccess(response -> recordSuccess(startedAt))
                    .doOnError(error -> recordResult(error, startedAt));
        }).onErrorResumeNext(error -> {
            if (error instanceof BusinessException) {
                return Single.error(error);
            }

            return Single.error(
                    new BusinessException("Client service is unavailable")
            );
        });
    }

    private void recordSuccess(long startedAt) {
        circuitBreaker.onSuccess(
                System.nanoTime() - startedAt,
                TimeUnit.NANOSECONDS
        );
    }

    private void recordResult(Throwable error, long startedAt) {
        long duration = System.nanoTime() - startedAt;

        if (isBusinessClientError(error)) {
            circuitBreaker.onSuccess(duration, TimeUnit.NANOSECONDS);
            return;
        }

        circuitBreaker.onError(duration, TimeUnit.NANOSECONDS, error);
    }

    private boolean isBusinessClientError(Throwable error) {
        return error instanceof BusinessException
                && error.getMessage() != null
                && error.getMessage().startsWith(
                "Client does not exist or is inactive"
        );
    }
}
