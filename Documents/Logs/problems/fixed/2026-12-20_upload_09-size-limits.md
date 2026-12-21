# Project: CCSP-CloudStorage

# Tasks

## 1.1 Upload size limits (audit 2026-12-20)

**Describe:** Read-only audit of the upload size policy against the validation list and `application.properties`. No source or config file was changed.

> Intel:
- 1. `Logic/BackEnd/src/main/java/com/solidsudogear/ccsp/Helpers/SystemConstants.java:33` declares `final Long MAX_BYTES = 52428800L` (50 MiB).
- 2. `Logic/BackEnd/src/main/java/com/solidsudogear/ccsp/Helpers/ServiceHelper.java:184-197` contains both size checks as commented-out code; there is no active `throw new FileSizeException` anywhere in the project.
- 3. `Logic/BackEnd/src/main/java/com/solidsudogear/ccsp/ServiceImp/uploadingServiceImp.java:82-84` still checks `file.isEmpty()` and throws `EmptyFileException` (which extends `FileValidationException`).
- 4. `Logic/BackEnd/src/main/resources/application.properties:21-22` sets `spring.servlet.multipart.max-file-size=10GB` and `max-request-size=10GB`.
- 5. `application.properties:18` sets `file-size-threshold=0`; the comment at line 16 says this prevents caching the whole file, which is inverted.
- 6. `Logic/BackEnd/pom.xml:8` uses Spring Boot 4.0.6 (Tomcat 11 consistent with the startup log), Tika 4.3.0.

> Problem:
- 1.1. `MAX_BYTES` is dead code: `size <= 0` and `size > MAX_BYTES` are commented out, so `FileSizeException` is never produced. The validation list correctly leaves size without `#DONE`.
- 1.2. No application cap is active, so the effective upload ceiling is the 10GB framework gate. A policy-rejected file is not rejected early: the full body is first written to a Tomcat temp file, then reaches `validateFile`.
- 1.3. `file-size-threshold=0` guarantees a temp file on disk for every part; it does not prevent buffering. The comment misstates what the setting does.
- 1.4. `GlobalExceptionHandler` has no handler for `MultipartException` / `MaxUploadSizeExceededException`, so the documented outcome "-> 413" is not implemented.

> Fix:
- 1.1. Added `detectFileSize()` and wired it into `validateFile()` (`ServiceHelper.java`).
- 1.2. Set framework gate to `max-file-size=55MB` / `max-request-size=60MB` above the 50 MiB app cap (`application.properties`).
- 1.3. Corrected the `file-size-threshold=0` comment in `application.properties`.
- 1.4. Added handlers for `MaxUploadSizeExceededException` and `FileSizeException` (413), plus `MultipartException` (400) and `FileStorageException` (500 generic).

> Done:
- 1. Done (verified 2026-12-21). Size checks run in `validateFile()` (`detectFileNameAndExtension` -> `detectFileSize` -> `detectFileContentType`). Config gate is 55MB/60MB, threshold comment corrected, and GlobalExceptionHandler maps size/storage/multipart as above.
