# Project: CCSP-CloudStorage

# Tasks

## 1.1 Unsafe/invalid original filename used for storage path

**Describe:** The upload flow uses the client-provided original filename directly to build the disk path and stored metadata.

> Intel:
- 1. `file.getOriginalFilename()` is used for disk path and DB `fileName` (`uploadingServiceImp.java:100,110,120`).
- 2. Path is built by concatenation: `Paths.get(uploadDir + File.separator + file.getOriginalFilename())`.
- 3. No sanitization or validation of the filename.

> Problem:

- 1.1. `getOriginalFilename()` can be null, empty-ish, or contain path separators (e.g. `../...`); concatenating it into a filesystem path with no sanitization is unsafe/invalid.

> Fix:

- 1.1. TBD (planned before first demo publish).

> Done:
- 1. Not done.
