# Project: CCSP-CloudStorage

# Tasks

## 1.1 Metadata (path/dates) set before upload success

**Describe:** Upload metadata fields are prepared before the file stream to disk has completed successfully.

> Intel:
- 1. `fileDto_to_fileMetaData()` sets `filePath`, `uploadedDate`, and `modifiedDate` (`uploadingServiceImp.java:100-107`).
- 2. `uploading()` calls `fileDto_to_fileMetaData()` before `UploadingStream(file)` (`uploadingServiceImp.java:78-81`).
- 3. Dates use `LocalDate.now().toString()` (date only, server clock/timezone).

> Problem:

- 1.1. `filePath`/dates are set before the stream succeeds (path should be confirmed after successful upload).
- 1.2. `uploadedDate`/`modifiedDate` use `LocalDate.now()` (date only, server clock/timezone), limiting accuracy.

> Fix:

- 1.1. TBD (planned before first demo publish).
- 1.2. TBD (planned before first demo publish).

> Done:
- 1. Not done.
