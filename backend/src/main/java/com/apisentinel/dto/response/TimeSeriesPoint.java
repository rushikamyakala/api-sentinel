package com.apisentinel.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimeSeriesPoint {
    private Instant timestamp;
    private Double value;
    private String label;
}
