# Project: CCSP-CloudStorage

# Tasks

## 1.1 Exception to HTTP status mapping (audit 2026-12-20)

**Describe:** Current `GlobalExceptionHandler` maps every custom exception to 400, including failures that are server-side.

> Intel:
- 1. `Logic/BackEnd/src/main/java/com/solidsudogear/ccsp/Exceptions/GlobalExceptionHandler.java:42-45` has one active handler: `FileValidationException` -> `ResponseEntity.badRequest()` (400). The per-exception handlers above it are commented out.
- 2. Every custom exception extends `FileValidationException`, including `FileStorageException` (`Exceptions/FileStorageException.java:4`) and `EmptyFileException`.
- 3. `ServiceHelper.java:233` throws `FileStorageException("Failed to store file: " + e.getMessage())`; an `IOException` message can contain a server filesystem path.
- 4. `uploadingServiceImp.java:107` throws `FileStorageException` when metadata saving fails.
- 5. `Documents/Logs/problems/2026-12-06_upload_08-error-surface.md` states only `EmptyFileException` and `FileStorageException` are handled; that entry is now stale.

> Problem:
- 1.1. Disk and database failures are returned as 400 (client error) instead of a 5xx response.
- 1.2. The 400 response body can expose `e.getMessage()` containing a server path (information leak).
- 1.3. The older error-surface problem log no longer matches the current handler.

> Fix:
- 1.1. Added a dedicated `FileStorageException` handler returning 500 (`GlobalExceptionHandler.java`).
- 1.2. Storage handler returns generic `"File storage failed"` (no exception message/path).
- 1.3. Updated `2026-12-06_upload_08-error-surface.md` to reflect current handler state.

> Done:
- 1.1. Done (verified 2026-12-21). `FileStorageException` -> 500 generic body.
- 1.2. Done (verified 2026-12-21). No `e.getMessage()` returned for storage failures.
- 1.3. Done (verified 2026-12-21). Old log updated; note that non-custom exceptions (DB/mapping/multipart parsing edge cases outside handlers) may still fall through to default Spring handling.
