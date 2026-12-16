package com.manoj.resumebuilder.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ResumeFileValidatorTest {

    @Test
    void shouldAcceptPdfWithValidSignature() {

        byte[] content = "%PDF-1.7".getBytes();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                content
        );

        assertDoesNotThrow(() ->
                ResumeFileValidator.validate(file, "pdf"));
    }

    @Test
    void shouldRejectPdfWithoutValidSignature() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "This is not a PDF".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () ->
                ResumeFileValidator.validate(file, "pdf"));
    }

    @Test
    void shouldAcceptDocxWithRequiredEntries() throws Exception {

        byte[] content = createDocxZip();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                content
        );

        assertDoesNotThrow(() ->
                ResumeFileValidator.validate(file, "docx"));
    }

    @Test
    void shouldRejectInvalidDocx() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.docx",
                "application/octet-stream",
                "Not a DOCX file".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () ->
                ResumeFileValidator.validate(file, "docx"));
    }

    private byte[] createDocxZip() throws Exception {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (ZipOutputStream zip = new ZipOutputStream(output)) {

            zip.putNextEntry(new ZipEntry("[Content_Types].xml"));
            zip.write("<Types></Types>".getBytes());
            zip.closeEntry();

            zip.putNextEntry(new ZipEntry("word/document.xml"));
            zip.write("<document></document>".getBytes());
            zip.closeEntry();
        }

        return output.toByteArray();
    }
}