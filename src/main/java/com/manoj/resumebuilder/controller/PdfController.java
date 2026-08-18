package com.manoj.resumebuilder.controller;

import com.lowagie.text.DocumentException;
import com.manoj.resumebuilder.dto.request.AiTextRequest;
import com.manoj.resumebuilder.pdf.PdfService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    @PostMapping("/download")
    public ResponseEntity<byte[]> downloadPdf(
            @Valid @RequestBody AiTextRequest request) {

        if (request == null
                || request.getContent() == null
                || request.getContent().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        try {

            byte[] pdf = pdfService.generateResumePdf(
                    request.getContent()
            );

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=resume.pdf"
                    )
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdf.length)
                    .body(pdf);

        } catch (DocumentException e) {

            return ResponseEntity
                    .internalServerError()
                    .build();

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }
}