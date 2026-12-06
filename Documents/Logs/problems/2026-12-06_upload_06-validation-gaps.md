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

- 1.1. TBD (planned before first demo publish).
- 1.2. TBD (planned before first demo publish).
- 1.3. TBD (planned before first demo publish).

> Done:
- 1. Not done.
