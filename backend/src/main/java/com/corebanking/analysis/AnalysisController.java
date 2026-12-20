package com.corebanking.analysis;

import com.corebanking.analysis.dtos.TransactionAnalysisResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analysis/transactions")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
@AnalysisSwagger.Resource
public class AnalysisController {
    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/weekly")
    @AnalysisSwagger.Weekly
    public List<TransactionAnalysisResponse> getWeeklyAnalysis(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {
        return analysisService.getWeeklyAnalysis(fromDate, toDate);
    }

    @GetMapping("/quarterly")
    public List<TransactionAnalysisResponse> getQuarterlyAnalysis(
            @RequestParam(required = false) Integer year) {
        return analysisService.getQuarterlyAnalysis(year);
    }

    @GetMapping("/yearly")
    public List<TransactionAnalysisResponse> getYearlyAnalysis() {
        return analysisService.getYearlyAnalysis();
    }
}
