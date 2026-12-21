# Project: CCSP-CloudStorage

# Tasks

## 1.1 Upload validation gaps

**Describe:** The upload flow performs minimal input validation before storing the file and metadata.

> Intel:
- 1. Only `file.isEmpty()` is checked (`uploadingServiceImp.java:73-75`).
- 2. `buffer.size.upload` is injected as `BufferSize` and used to allocate the read buffer (`uploadingServiceImp.java:53-54,129`).
- 3. No checks for filename, content type, size limits, or buffer validity.

> Problem:

- 1.1. Only `file.isEmpty()` is checked; no guard for missing filename.
- 1.2. No content-type/size limit validation.
- 1.3. No guard for zero/invalid `buffer.size.upload` (bad/missing property can fail context startup; `BufferSize <= 0` would break the read loop).

> Fix:

- 1.1. `validateFile()` now checks filename/null/blank/pattern and extension via `detectFileNameAndExtension()`; `uploading()` no longer relies on `file.isEmpty()` for name validation.
- 1.2. `detectFileContentType()` and `detectFileSize()` added and wired in `validateFile()`.
- 1.3. TBD (buffer size still not validated).

> Done:
- 1.1. Done (verified 2026-12-21). Filename/extension validation is active.
- 1.2. Done (verified 2026-12-21). Content-type and size validation are active.
- 1.3. Not done. `buffer.size.upload` / `BufferSize` still has no guard.
