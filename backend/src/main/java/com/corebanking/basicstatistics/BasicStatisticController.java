package com.corebanking.basicstatistics;

import com.corebanking.basicstatistics.dtos.LocationStatisticResponse;
import com.corebanking.basicstatistics.dtos.TierStatisticResponse;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/basic-statistics")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
@BasicStatisticSwagger.Resource
public class BasicStatisticController {
    private final BasicStatisticService basicStatisticService;

    public BasicStatisticController(BasicStatisticService basicStatisticService) {
        this.basicStatisticService = basicStatisticService;
    }

    @GetMapping("/accounts-transactions-by-tier")
    @BasicStatisticSwagger.ByTier
    public List<TierStatisticResponse> getAccountAndTransactionStatisticsByTier() {
        return basicStatisticService.getAccountAndTransactionStatisticsByTier();
    }

    @GetMapping("/customers-by-location")
    @BasicStatisticSwagger.ByLocation
    public List<LocationStatisticResponse> getCustomerStatisticsByLocation() {
        return basicStatisticService.getCustomerStatisticsByLocation();
    }
}
