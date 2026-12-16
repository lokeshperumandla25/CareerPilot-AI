package com.manoj.resumebuilder.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.zip.ZipFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ResumeFileValidator {

    private ResumeFileValidator() {
    }

    public static void validate(MultipartFile file, String extension) {

        try {
            byte[] bytes = file.getBytes();

            if (extension.equals("pdf")) {
                validatePdf(bytes);
            } else if (extension.equals("docx")) {
                validateDocx(file);
            } else {
                throw new IllegalArgumentException(
                        "Only PDF and DOCX files are supported");
            }

        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Unable to validate uploaded document", ex);
        }
    }

    private static void validatePdf(byte[] bytes) {

        if (bytes.length < 5
                || bytes[0] != '%'
                || bytes[1] != 'P'
                || bytes[2] != 'D'
                || bytes[3] != 'F'
                || bytes[4] != '-') {

            throw new IllegalArgumentException(
                    "Invalid PDF file content");
        }
    }

    private static void validateDocx(MultipartFile file)
            throws IOException {

        Path tempFile = Files.createTempFile("resume-validation-", ".docx");

        try (var inputStream = file.getInputStream()) {
            Files.copy(
                    inputStream,
                    tempFile,
                    StandardCopyOption.REPLACE_EXISTING
            );


            try (ZipFile zipFile = new ZipFile(tempFile.toFile())) {

                if (zipFile.getEntry("[Content_Types].xml") == null
                        || zipFile.getEntry("word/document.xml") == null) {

                    throw new IllegalArgumentException(
                            "Invalid DOCX file content");
                }
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}