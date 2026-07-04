package com.apisentinel.controller;

import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.dto.response.ResponseHistoryDto;
import com.apisentinel.service.impl.ResponseHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
@Tag(name = "Response History", description = "Per-API check history")
public class HistoryController {

    private final ResponseHistoryService responseHistoryService;

    @GetMapping("/apis/{apiId}")
    @Operation(summary = "Get response history for an API")
    public ResponseEntity<ApiResult<Page<ResponseHistoryDto>>> getHistory(
            @PathVariable Long apiId,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(ApiResult.success(responseHistoryService.getHistory(apiId, pageable)));
    }
}
