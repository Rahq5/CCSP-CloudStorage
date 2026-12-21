package com.solidsudogear.ccsp.Helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.solidsudogear.ccsp.Exceptions.FileContentException;
import com.solidsudogear.ccsp.Exceptions.FileExtensionException;
import com.solidsudogear.ccsp.Exceptions.FileNameException;
import com.solidsudogear.ccsp.Exceptions.FileSizeException;

/**
 * Unit tests for ServiceHelper.
 *
 * These tests cover the validation cases listed in "TEST CASES TEMP.md":
 * - filename validation
 * - content-type validation
 * - size validation
 *
 * Notes:
 * - This is a plain unit test (no Spring context). We create ServiceHelper with "new"
 *   and inject its package-private dependency (systemConstants) manually.
 * - MockMultipartFile is used to simulate an uploaded file (name, filename, content-type, bytes).
 */
class ServiceHelperTest {

    private ServiceHelper serviceHelper;
    private SystemConstants systemConstants;

    @BeforeEach
    void setUp() throws Exception {
        // Create the class under test.
        serviceHelper = new ServiceHelper();

        // SystemConstants holds the allow-lists and MAX_BYTES used by ServiceHelper.
        // It is normally injected by Spring (@Autowired), so in this unit test we set it manually.
        systemConstants = new SystemConstants();
        setField(serviceHelper, "systemConstants", systemConstants);
    }

    // -------------------------------------------------------------------------
    // Filename test cases
    // -------------------------------------------------------------------------

    @Test
    void detectFileNameAndExtension_whenFilenameDoesNotMatchAllowedPattern_throwsFileNameException() {
        // Arrange: a filename with a space is not allowed by the name pattern.
        // The test-case spec expects an invalid name pattern to be rejected.
        MultipartFile file = new MockMultipartFile(
                "file",
                "bad name.pdf",
                "application/pdf",
                new byte[] {1, 2, 3});

        // Act + Assert: validation should reject the filename.
        assertThrows(FileNameException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenFilenameIsNull_throwsFileNameException() {
        // Arrange: MultipartFile with a null original filename.
        // We use a simple MultipartFile stub because MockMultipartFile does not accept a null filename cleanly for this case.
        MultipartFile file = new MultipartFileStub(null, "application/pdf", new byte[] {1, 2, 3});

        // Act + Assert: null filename must be rejected.
        assertThrows(FileNameException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenFilenameIsEmpty_throwsFileNameException() {
        // Arrange: empty filename ("") has no valid name content.
        MultipartFile file = new MockMultipartFile(
                "file",
                "",
                "application/pdf",
                new byte[] {1, 2, 3});

        // Act + Assert: empty filename must be rejected.
        assertThrows(FileNameException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenFilenameHasNoDotExtension_throwsFileExtensionException() {
        // Arrange: "report" has no '.' so there is no extension to validate.
        MultipartFile file = new MockMultipartFile(
                "file",
                "report",
                "application/pdf",
                new byte[] {1, 2, 3});

        // Act + Assert: missing extension must be rejected.
        assertThrows(FileExtensionException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenExtensionIsNotInAllowList_throwsFileExtensionException() {
        // Arrange: ".exe" is not present in SystemConstants.ALLOWED_EXT.
        MultipartFile file = new MockMultipartFile(
                "file",
                "virus.exe",
                "application/octet-stream",
                new byte[] {1, 2, 3});

        // Act + Assert: disallowed extension must be rejected.
        assertThrows(FileExtensionException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenFilenameStartsWithLeadingDot_throwsFileNameException() {
        // Arrange: ".record" starts with a dot, which fails the filename pattern (must start with A-Z/a-z/0-9).
        MultipartFile file = new MockMultipartFile(
                "file",
                ".record",
                "text/plain",
                new byte[] {1, 2, 3});

        // Act + Assert: leading-dot filename must be rejected as an invalid filename.
        assertThrows(FileNameException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    @Test
    void detectFileNameAndExtension_whenFilenameHasDoubleExtension_throwsFileExtensionException() {
        // Arrange: "records.pdf.exe" ends with ".exe" (the last extension).
        // The last extension is checked and ".exe" is not allow-listed.
        MultipartFile file = new MockMultipartFile(
                "file",
                "records.pdf.exe",
                "application/pdf",
                new byte[] {1, 2, 3});

        // Act + Assert: dangerous double extension must be rejected.
        assertThrows(FileExtensionException.class, () -> serviceHelper.detectFileNameAndExtension(file));
    }

    // -------------------------------------------------------------------------
    // Content-type test cases
    // -------------------------------------------------------------------------

    @Test
    void detectFileContentType_whenHeaderContentTypeIsNull_throwsFileContentException() {
        // Arrange: content type header is missing (null).
        MultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                null,
                minimalPdfBytes());

        // Act + Assert: missing header must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    @Test
    void detectFileContentType_whenHeaderContentTypeIsBlank_throwsFileContentException() {
        // Arrange: content type header exists but is blank.
        MultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                "   ",
                minimalPdfBytes());

        // Act + Assert: blank header must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    @Test
    void detectFileContentType_whenHeaderContentTypeIsWildcard_throwsFileContentException() {
        // Arrange: "*/*" is a wildcard type/subtype and does not describe a concrete file type.
        MultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                "*/*",
                minimalPdfBytes());

        // Act + Assert: wildcard content type must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    @Test
    void detectFileContentType_whenHeaderSubtypeIsWildcard_throwsFileContentException() {
        // Arrange: "image/*" has a wildcard subtype and is also too vague.
        MultipartFile file = new MockMultipartFile(
                "file",
                "photo.png",
                "image/*",
                minimalPngBytes());

        // Act + Assert: wildcard subtype must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    @Test
    void detectFileContentType_whenHeaderDoesNotMatchBodyType_throwsFileContentException() {
        // Arrange: bytes are a real PNG, but the declared header says PDF.
        // Tika detects image/png from bytes; header says application/pdf -> mismatch.
        MultipartFile file = new MockMultipartFile(
                "file",
                "photo.png",
                "application/pdf",
                minimalPngBytes());

        // Act + Assert: header/body mismatch must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    @Test
    void detectFileContentType_whenDetectedBodyTypeIsNotInAllowList_throwsFileContentException() {
        // Arrange: random bytes are detected as application/octet-stream by Tika.
        // We declare application/octet-stream too, so the header-vs-body check passes,
        // then the allow-list check rejects because octet-stream is not allowed.
        MultipartFile file = new MockMultipartFile(
                "file",
                "unknown.bin",
                "application/octet-stream",
                new byte[] {0x00, 0x01, 0x02, 0x03, 0x04, 0x05});

        // Act + Assert: detected type outside DETECTED_ALLOW_LIST must be rejected.
        assertThrows(FileContentException.class, () -> serviceHelper.detectFileContentType(file));
    }

    // -------------------------------------------------------------------------
    // Size test cases
    // -------------------------------------------------------------------------

    @Test
    void detectFileSize_whenFileIsEmpty_throwsFileSizeException() {
        // Arrange: empty file has size 0 bytes.
        MultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                "application/pdf",
                new byte[0]);

        // Act + Assert: zero-byte file must be rejected.
        FileSizeException ex = assertThrows(FileSizeException.class, () -> serviceHelper.detectFileSize(file));
        assertEquals("ERROR: File is empty", ex.getMessage());
    }

    @Test
    void detectFileSize_whenFileIsLargerThanMaxBytes_throwsFileSizeException() {
        // Arrange: create a file just 1 byte larger than MAX_BYTES.
        // We only need the reported size to be over the limit; content bytes are not inspected by detectFileSize.
        long tooLarge = systemConstants.MAX_BYTES + 1;
        MultipartFile file = new SizeOnlyMultipartFile("report.pdf", "application/pdf", tooLarge);

        // Act + Assert: file larger than the configured max must be rejected.
        assertThrows(FileSizeException.class, () -> serviceHelper.detectFileSize(file));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Sets a private field by reflection.
     * Used because this is a plain unit test (no Spring context) and ServiceHelper
     * normally gets systemConstants/uploadDir/bufferSize injected.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Minimal bytes that look like a PDF.
     * Tika uses file signatures ("magic bytes"), so "%PDF-" is enough for detection in tests.
     */
    private static byte[] minimalPdfBytes() {
        return "%PDF-1.4\n%test".getBytes();
    }

    /**
     * Minimal PNG signature bytes.
     * These are the standard first bytes of a PNG file, which Tika detects as image/png.
     */
    private static byte[] minimalPngBytes() {
        return new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, // PNG signature
                0x00, 0x00, 0x00, 0x0D,                                     // IHDR chunk length
                0x49, 0x48, 0x44, 0x52                                      // "IHDR"
        };
    }

    /**
     * Small MultipartFile stub used only when we need a null original filename.
     */
    private static class MultipartFileStub implements MultipartFile {
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        private MultipartFileStub(String originalFilename, String contentType, byte[] content) {
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content == null ? 0 : content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content == null ? new byte[0] : content);
        }

        @Override
        public void transferTo(java.io.File dest) {
            throw new UnsupportedOperationException("not needed in this test");
        }
    }

    /**
     * MultipartFile stub that reports a specific size.
     * Used for the "larger than MAX_BYTES" case so the test does not allocate a real 50MB+ byte array.
     */
    private static class SizeOnlyMultipartFile implements MultipartFile {
        private final String originalFilename;
        private final String contentType;
        private final long size;

        private SizeOnlyMultipartFile(String originalFilename, String contentType, long size) {
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.size = size;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return size == 0;
        }

        @Override
        public long getSize() {
            return size;
        }

        @Override
        public byte[] getBytes() {
            return new byte[0];
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(new byte[0]);
        }

        @Override
        public void transferTo(java.io.File dest) {
            throw new UnsupportedOperationException("not needed in this test");
        }
    }
}
