
package com.manoj.resumebuilder.service;

import com.manoj.resumebuilder.entity.UploadedResume;
import com.manoj.resumebuilder.entity.UploadedResumeStatus;
import com.manoj.resumebuilder.entity.User;
import com.manoj.resumebuilder.exception.ResourceNotFoundException;
import com.manoj.resumebuilder.repository.UploadedResumeRepository;
import com.manoj.resumebuilder.repository.UserRepository;
import com.manoj.resumebuilder.service.impl.ResumeDocumentTextExtractorImpl;
import com.manoj.resumebuilder.service.impl.ResumeUploadServiceImpl;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.manoj.resumebuilder.dto.response.UploadedResumeDownload;
import org.springframework.core.io.Resource;

class ResumeUploadServiceImplTest {

    private UserRepository userRepository;
    private UploadedResumeRepository uploadedResumeRepository;
    private ResumeDocumentTextExtractor textExtractor;
    private ResumeUploadServiceImpl service;

    @TempDir
    Path tempDir;

    private User user;

    private static final String EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);
        uploadedResumeRepository = mock(UploadedResumeRepository.class);
        textExtractor = new ResumeDocumentTextExtractorImpl();

        service = new ResumeUploadServiceImpl(
                userRepository,
                uploadedResumeRepository,
                textExtractor,
                tempDir.resolve("uploads").toString()
        );

        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail(EMAIL);
        user.setPassword("password123");

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(uploadedResumeRepository.save(any(UploadedResume.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldUploadValidPdfSuccessfully() throws IOException {

        MultipartFile file = createPdfFile();

        UploadedResume result = service.uploadResume(file, EMAIL);

        assertNotNull(result);
        assertEquals("resume.pdf", result.getOriginalFilename());
        assertEquals("application/pdf", result.getContentType());
        assertEquals(UploadedResumeStatus.PARSED, result.getStatus());
        assertEquals(user, result.getUser());
        assertTrue(result.getExtractedText().contains("Java Spring Boot"));

        Path storedFile = tempDir.resolve("uploads")
                .resolve(result.getStorageKey());

        assertTrue(Files.exists(storedFile));
        assertArrayEquals(file.getBytes(), Files.readAllBytes(storedFile));

        verify(uploadedResumeRepository).save(any(UploadedResume.class));
    }

    @Test
    void shouldUploadValidDocxSuccessfully() throws IOException {

        MultipartFile file = createDocxFile();

        UploadedResume result = service.uploadResume(file, EMAIL);

        assertNotNull(result);
        assertEquals("resume.docx", result.getOriginalFilename());
        assertEquals(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                result.getContentType()
        );
        assertEquals(UploadedResumeStatus.PARSED, result.getStatus());
        assertTrue(result.getExtractedText().contains("Java Spring Boot"));

        Path storedFile = tempDir.resolve("uploads")
                .resolve(result.getStorageKey());

        assertTrue(Files.exists(storedFile));

        verify(uploadedResumeRepository).save(any(UploadedResume.class));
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
                () -> service.uploadResume(file, EMAIL)
        );

        verify(uploadedResumeRepository, never()).save(any());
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
                () -> service.uploadResume(file, EMAIL)
        );

        verify(uploadedResumeRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidPdfContent() {

        MultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "This is not a PDF".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.uploadResume(file, EMAIL)
        );

        verify(uploadedResumeRepository, never()).save(any());
    }

    @Test
    void shouldRejectFileLargerThanFiveMb() {

        byte[] oversizedContent = new byte[5 * 1024 * 1024 + 1];

        MultipartFile file = new MockMultipartFile(
                "file",
                "large-resume.pdf",
                "application/pdf",
                oversizedContent
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.uploadResume(file, EMAIL)
        );

        verify(uploadedResumeRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() throws IOException {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        MultipartFile file = createPdfFile();

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.uploadResume(file, EMAIL)
        );

        verify(uploadedResumeRepository, never()).save(any());
    }

    @Test
    void shouldDeleteStoredFileWhenRepositorySaveFails()
            throws IOException {

        MultipartFile file = createPdfFile();

        when(uploadedResumeRepository.save(any(UploadedResume.class)))
                .thenThrow(new RuntimeException("Database failure"));

        assertThrows(
                IllegalStateException.class,
                () -> service.uploadResume(file, EMAIL)
        );

        Path uploadDirectory = tempDir.resolve("uploads");

        assertTrue(Files.exists(uploadDirectory));

        try (Stream<Path> files = Files.list(uploadDirectory)) {
            assertEquals(0, files.count());
        }

        verify(uploadedResumeRepository).save(any(UploadedResume.class));
    }

    @Test
    void shouldSanitizeOriginalFilename() throws IOException {

        MultipartFile file = new MockMultipartFile(
                "file",
                "../../resume.pdf",
                "application/pdf",
                createPdfBytes()
        );

        UploadedResume result = service.uploadResume(file, EMAIL);

        assertEquals("resume.pdf", result.getOriginalFilename());
    }

    @Test
    void shouldDownloadUploadedResumeSuccessfully() throws IOException {

        Path uploadDirectory = tempDir.resolve("uploads");
        Files.createDirectories(uploadDirectory);

        Path storedFile = uploadDirectory.resolve("test-resume.pdf");
        byte[] content = "Test resume content".getBytes();
        Files.write(storedFile, content);

        UploadedResume uploadedResume = new UploadedResume();
        uploadedResume.setUser(user);
        uploadedResume.setOriginalFilename("resume.pdf");
        uploadedResume.setStorageKey("test-resume.pdf");
        uploadedResume.setContentType("application/pdf");
        uploadedResume.setFileSize((long) content.length);
        uploadedResume.setStatus(UploadedResumeStatus.PARSED);

        when(uploadedResumeRepository.findByIdAndUserEmail(1L, EMAIL))
                .thenReturn(Optional.of(uploadedResume));

        UploadedResumeDownload result =
                service.downloadUploadedResume(1L, EMAIL);

        assertNotNull(result);
        assertEquals("resume.pdf", result.getFilename());
        assertEquals("application/pdf", result.getContentType());
        assertEquals(content.length, result.getFileSize());

        Resource resource = result.getResource();

        assertTrue(resource.exists());
        assertArrayEquals(content, resource.getInputStream().readAllBytes());

        verify(uploadedResumeRepository)
                .findByIdAndUserEmail(1L, EMAIL);
    }

    @Test
    void shouldNotDownloadAnotherUsersResume() {

        when(uploadedResumeRepository.findByIdAndUserEmail(1L, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.downloadUploadedResume(1L, EMAIL)
        );

        verify(uploadedResumeRepository, never())
                .delete(any(UploadedResume.class));
    }

    @Test
    void shouldThrowWhenUploadedResumeFileIsMissing() {

        UploadedResume uploadedResume = new UploadedResume();
        uploadedResume.setUser(user);
        uploadedResume.setOriginalFilename("resume.pdf");
        uploadedResume.setStorageKey("missing-resume.pdf");
        uploadedResume.setContentType("application/pdf");
        uploadedResume.setFileSize(100L);

        when(uploadedResumeRepository.findByIdAndUserEmail(1L, EMAIL))
                .thenReturn(Optional.of(uploadedResume));

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.downloadUploadedResume(1L, EMAIL)
        );
    }

    @Test
    void shouldDeleteUploadedResumeSuccessfully() throws IOException {

        Path uploadDirectory = tempDir.resolve("uploads");
        Files.createDirectories(uploadDirectory);

        Path storedFile = uploadDirectory.resolve("delete-resume.pdf");
        Files.writeString(storedFile, "Test resume content");

        UploadedResume uploadedResume = new UploadedResume();
        uploadedResume.setUser(user);
        uploadedResume.setOriginalFilename("resume.pdf");
        uploadedResume.setStorageKey("delete-resume.pdf");
        uploadedResume.setContentType("application/pdf");
        uploadedResume.setFileSize(Files.size(storedFile));

        when(uploadedResumeRepository.findByIdAndUserEmail(1L, EMAIL))
                .thenReturn(Optional.of(uploadedResume));

        service.deleteUploadedResume(1L, EMAIL);

        assertFalse(Files.exists(storedFile));

        verify(uploadedResumeRepository).delete(uploadedResume);
    }

    @Test
    void shouldNotDeleteAnotherUsersResume() {

        when(uploadedResumeRepository.findByIdAndUserEmail(1L, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteUploadedResume(1L, EMAIL)
        );

        verify(uploadedResumeRepository, never())
                .delete(any(UploadedResume.class));
    }

    private MultipartFile createPdfFile() throws IOException {

        return new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                createPdfBytes()
        );
    }

    private byte[] createPdfBytes() throws IOException {

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(document, page)) {

                contentStream.beginText();
                contentStream.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Java Spring Boot MySQL");
                contentStream.endText();
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    private MultipartFile createDocxFile() throws IOException {

        byte[] docxBytes;

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            document.createParagraph()
                    .createRun()
                    .setText("Java Spring Boot MySQL");

            document.write(outputStream);
            docxBytes = outputStream.toByteArray();
        }

        return new MockMultipartFile(
                "file",
                "resume.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                docxBytes
        );
    }
}
