package com.solidsudogear.ccsp.ServiceImp;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.modelmapper.ModelMapper;
import org.springframework.mock.web.MockMultipartFile;

import com.solidsudogear.ccsp.Entity.FileMetaData;
import com.solidsudogear.ccsp.Exceptions.FileStorageException;
import com.solidsudogear.ccsp.Repositories.FileRepo;

class uploadingServiceImpTest {

    // JUnit creates a temporary directory for this test and deletes it after.
    // We use it as uploadDir so the test does not touch real project files.
    @TempDir
    Path uploadDir;

    private FileRepo fileRepo;
    private uploadingServiceImp service;

    @BeforeEach
    void setUp() throws Exception {
        // 1) Create a fake FileRepo (mock). We control its behavior in the test.
        fileRepo = mock(FileRepo.class);

        // 2) Create the real service with the mocked repo and a real ModelMapper.
        service = new uploadingServiceImp(fileRepo, new ModelMapper(), null);

        // 3) Inject @Value fields manually (no Spring context in this unit test).
        setField(service, "uploadDir", uploadDir.toString());
        setField(service, "BufferSize", 8192);
    }

    @Test
    void uploading_whenMetadataSaveFails_deletesStoredFileAndThrows() throws Exception {
        // Arrange: build an in-memory multipart file (this is what the controller would pass).
        MockMultipartFile file = new MockMultipartFile(
                "file", "hello.txt", "text/plain", "hello".getBytes());

        // Arrange: simulate DB failure when metadata is saved.
        // This makes fileRepo.save(...) throw instead of saving.
        when(fileRepo.save(any(FileMetaData.class))).thenThrow(new RuntimeException("DB down"));

        // Act + Assert: calling uploading() should fail with FileStorageException.
        // (The service should roll back the disk file, then throw this exception.)
        FileStorageException ex = assertThrows(FileStorageException.class, () -> service.uploading(file));

        // Assert: the exception message shows the rollback happened.
        assertTrue(ex.getMessage().contains("rolled back"));

        // Assert: the binary file must NOT remain in uploadDir (orphan-file cleanup).
        assertFalse(Files.exists(uploadDir.resolve("hello.txt")),
                "orphan disk file should be deleted when metadata save fails");

        // Assert: confirm we actually reached the DB save call.
        verify(fileRepo).save(any(FileMetaData.class));
    }

    // Helper for unit tests: sets private fields like uploadDir/BufferSize without Spring.
    private static void setField(Object target, String name, Object value) throws Exception {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
