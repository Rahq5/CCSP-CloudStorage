# Project: CCSP-CloudStorage

# Tasks

## 1.1 Incomplete error/exception surface for upload/get flows

**Describe:** Upload/get flows can throw exceptions beyond the custom ones currently handled, resulting in default container error responses.

> Intel:
- 1. `GlobalExceptionHandler` handles only `EmptyFileException` (400) and `FileStorageException` (500) (`Exceptions/GlobalExceptionHandler.java`).
- 2. Upload flow can also surface `InvalidPathException`, `NullPointerException`, ModelMapper mapping exceptions, Spring Data/DB exceptions, and multipart/binding exceptions before controller execution.
- 3. Get-all flow can surface `DataAccessException` (DB) and ModelMapper mapping exceptions.

> Problem:

- 1.1. Failures throw `FileStorageException`/other exceptions; only two custom exceptions are handled, so other errors fall to the container/Spring Boot default 500 error response.

> Fix:

- 1.1. Partial. `GlobalExceptionHandler` now handles `MaxUploadSizeExceededException` (413), `FileSizeException` (413), `FileStorageException` (500 generic), `MultipartException` (400 malformed), and `FileValidationException` (400 fallback).

> Done:
- 1. Partial (verified 2026-12-21). Main upload custom exceptions and framework size/multipart cases are mapped. Still not covered explicitly: `DataAccessException`/DB errors, ModelMapper mapping exceptions, `InvalidPathException`/`NullPointerException`, and other unexpected runtime errors (currently fall to Spring Boot default).
