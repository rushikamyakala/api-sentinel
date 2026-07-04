package com.apisentinel.report;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.apisentinel.entity.Api;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfReportService {

    public byte[] generateApiReport(List<Api> apis) {

        try {

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            Document document = new Document();

            PdfWriter.getInstance(document, out);

            document.open();

            document.add(new Paragraph("API Sentinel Report"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Registered APIs"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);

            table.addCell("Name");
            table.addCell("Method");
            table.addCell("Status");
            table.addCell("Response");

            for (Api api : apis) {

                table.addCell(api.getName());
                table.addCell(api.getMethod().toString());
                table.addCell(api.getLastStatus().toString());

                table.addCell(
                        api.getLastResponseTime() == null
                                ? "-"
                                : api.getLastResponseTime() + " ms"
                );
            }

            document.add(table);

            document.close();

            return out.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(e);

        }

    }

}