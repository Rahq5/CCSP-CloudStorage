# Project: CCSP-CloudStorage

# Tasks

## 1.1 Disk/DB ordering causes partial-failure orphan files

**Describe:** The upload flow writes the file to disk before saving metadata to the database, with no cleanup/rollback on failure.

> Intel:
- 1. `UploadingStream(file)` runs before `fileRepo.save(fileMetaData)` (`uploadingServiceImp.java:81-86`).
- 2. No cleanup of the written file if DB save fails.
- 3. No `@Transactional` on the service method; disk is not transactional.

> Problem:

- 1.1. If DB save fails after a successful disk write, an orphan file remains on disk with no metadata row. No cleanup/rollback exists. (Disk isn’t transactional; also no `@Transactional` on the service.)

> Fix:

- 1.1. TBD (planned before first demo publish).

> Done:
- 1. Not done.
