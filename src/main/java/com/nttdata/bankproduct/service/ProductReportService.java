package com.nttdata.bankproduct.service;

import com.nttdata.bankproduct.dto.response.ProductMovementSummaryResponse;
import io.reactivex.rxjava3.core.Single;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductReportService {

    Single<List<ProductMovementSummaryResponse>> summarizeMovementsByProductType(
            LocalDateTime from,
            LocalDateTime to
    );
}
