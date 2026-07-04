package com.apisentinel.report;

import com.apisentinel.entity.Api;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CsvReportService {

    public byte[] generateApiReport(List<Api> apis) {

        StringBuilder csv = new StringBuilder();

        csv.append("Name,Method,Status,Response Time(ms)\n");

        for (Api api : apis) {

            csv.append(api.getName()).append(",");
            csv.append(api.getMethod()).append(",");
            csv.append(api.getLastStatus()).append(",");
            csv.append(api.getLastResponseTime() == null ? "" : api.getLastResponseTime());
            csv.append("\n");

        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);

    }

}