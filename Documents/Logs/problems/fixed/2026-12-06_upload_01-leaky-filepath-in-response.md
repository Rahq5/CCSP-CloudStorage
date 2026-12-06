# Project: CCSP-CloudStorage

# Tasks

## 1.1 Leaky/shape details in get-all-files response

**Describe:** The get-all-files response exposes internal server storage details to the client.

> Intel:
- 1. `FileResponseDTO` includes `filePath` (server filesystem path).
- 2. `getAllServiceImp.getFiles()` maps `FileMetaData` -> `FileResponseDTO` via ModelMapper (`getAllServiceImp.java:54-62`).
- 3. ModelMapper field mapping aligns by name/type, so it silently carries over whatever is stored (including duplicated/overwritten-path cases).

> Problem:

- 1.1. Response includes `filePath` (server filesystem path) via `FileResponseDTO`, leaking internal filesystem layout/structure to the client.

> Fix:

- 1.1. TBD (planned before first demo publish).

> Done:
- 1. Not done.
