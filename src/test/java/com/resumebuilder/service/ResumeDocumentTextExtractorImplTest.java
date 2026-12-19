package com.resumebuilder.service;

import com.resumebuilder.service.ResumeDocumentTextExtractor;
import com.resumebuilder.service.impl.ResumeDocumentTextExtractorImpl;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ResumeDocumentTextExtractorImplTest {

    private ResumeDocumentTextExtractor extractor;

    @BeforeEach
    void setUp() {
        extractor = new ResumeDocumentTextExtractorImpl();
    }

    @Test
    void shouldExtractTextFromPdf() throws IOException {

        byte[] pdfBytes;

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(document, page)) {

                contentStream.beginText();
                contentStream.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Java Spring Boot MySQL");
                contentStream.endText();
            }

            document.save(outputStream);
            pdfBytes = outputStream.toByteArray();
        }

        MultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                pdfBytes
        );

        String result = extractor.extractText(file);

        assertTrue(result.contains("Java Spring Boot MySQL"));
    }

    @Test
    void shouldExtractTextFromDocx() throws IOException {

        byte[] docxBytes;

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            document.createParagraph()
                    .createRun()
                    .setText("Java Spring Boot MySQL");

            document.write(outputStream);
            docxBytes = outputStream.toByteArray();
        }

        MultipartFile file = new MockMultipartFile(
                "file",
                "resume.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                docxBytes
        );

        String result = extractor.extractText(file);

        assertTrue(result.contains("Java Spring Boot MySQL"));
    }

    @Test
    void shouldRejectNullFile() {

        assertThrows(
                IllegalArgumentException.class,
                () -> extractor.extractText(null)
        );
    }

    @Test
    void shouldRejectEmptyFile() {

        MultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> extractor.extractText(file)
        );
    }

    @Test
    void shouldRejectUnsupportedFileType() {

        MultipartFile file = new MockMultipartFile(
                "file",
                "resume.txt",
                "text/plain",
                "Some resume text".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> extractor.extractText(file)
        );
    }

    @Test
    void shouldRejectPdfWithoutReadableText() throws IOException {

        byte[] pdfBytes;

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            document.addPage(new PDPage());
            document.save(outputStream);
            pdfBytes = outputStream.toByteArray();
        }

        MultipartFile file = new MockMultipartFile(
                "file",
                "empty-resume.pdf",
                "application/pdf",
                pdfBytes
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> extractor.extractText(file)
        );
    }
}
