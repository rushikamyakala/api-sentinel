package com.apisentinel.controller;

import com.apisentinel.entity.Api;
import com.apisentinel.report.PdfReportService;
import com.apisentinel.repository.ApiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.apisentinel.report.CsvReportService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final PdfReportService pdfReportService;
    private final ApiRepository apiRepository;
    private final CsvReportService csvReportService;

    @GetMapping("/apis/pdf")
    public ResponseEntity<byte[]> exportApisPdf() {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        List<Api> apis = apiRepository.findByUserEmail(email);

        byte[] pdf = pdfReportService.generateApiReport(apis);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=api-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }   
    @GetMapping("/apis/csv")
public ResponseEntity<byte[]> exportApisCsv() {

    String email = SecurityContextHolder.getContext().getAuthentication().getName();

    List<Api> apis = apiRepository.findByUserEmail(email);

    byte[] csv = csvReportService.generateApiReport(apis);

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=api-report.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(csv);

}

}