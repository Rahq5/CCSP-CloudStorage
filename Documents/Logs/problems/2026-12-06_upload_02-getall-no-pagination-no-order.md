# Project: CCSP-CloudStorage

# Tasks

## 1.1 Get-all-files returns everything with no ordering

**Describe:** The get-all-files service loads and returns all file metadata rows without pagination, filtering, or defined ordering.

> Intel:
- 1. `fileRepo.findAll()` loads all rows into memory (`getAllServiceImp.java:54`).
- 2. Results are mapped one-by-one to `FileResponseDTO` and returned as a full list (`getAllServiceImp.java:56-62`).
- 3. No pagination/filtering and no defined ordering.

> Problem:

- 1.1. `findAll()` returns the full dataset into memory with no pagination/filtering and no defined ordering; this does not scale and result order is not guaranteed.

> Fix:

- 1.1. TBD (planned before first demo publish). (Open question noted by owner: "what should be fixed here?")

> Done:
- 1. Not done.
