
package com.manoj.resumebuilder.service.impl;

import com.manoj.resumebuilder.service.ResumeDocumentTextExtractor;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

@Service
public class ResumeDocumentTextExtractorImpl implements ResumeDocumentTextExtractor {

    @Override
    public String extractText(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file cannot be empty");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }

        String extension = filename.substring(filename.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        try {
            String extractedText;

            switch (extension) {
                case "pdf" -> extractedText = extractPdfText(file);
                case "docx" -> extractedText = extractDocxText(file);
                default -> throw new IllegalArgumentException(
                        "Only PDF and DOCX files are supported");
            }

            if (extractedText == null || extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "No readable text found in the uploaded document");
            }

            return extractedText.trim();

        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Unable to read the uploaded document", ex);
        }
    }

    private String extractPdfText(MultipartFile file) throws IOException {

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(document);
        }
    }

    private String extractDocxText(MultipartFile file) throws IOException {

        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

            return extractor.getText();
        }
    }
}
