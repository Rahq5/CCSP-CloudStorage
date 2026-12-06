# ADR-001: Store file size as canonical bytes; frontend formats display

- Status: Accepted
- Date: 2026-12-06
- Affects: C3: Storage/Metadata Component, `com.solidsudogear.ccsp.Entity.FileMetaData`, `DTOs/*`, upload/get services, frontend file-size display
- Tags: storage, metadata, file-size, bytes, frontend

## Context
- File size was stored as `String` with unclear semantics (raw bytes vs formatted MB/GB).
- `MultipartFile.getSize()` returns the file size in bytes (`long`), and the backend now uses `Long` for size.
- A decision was needed: store a converted unit (e.g. KB) in backend/DB, or store bytes and let the frontend format for display.

## Decision
I will store file size as the canonical (authoritative) byte count (`Long`, bytes) in the backend/DB. The frontend will convert bytes to KB/MB/GB for display based on user preference.

## Alternatives considered
- Option A: Store KB by default in backend/DB — loses precision for sub-KB files, requires rounding rules, and still needs conversion for MB/GB; unit base (1000 vs 1024) must be defined.
- Option B: Store formatted size string (e.g. "10 MB") — not canonical, loses exact value, and makes sorting/filtering/comparison inconsistent.

## Consequences
+ Exact size is preserved (no rounding/precision loss).
+ Backend stays simple: save the byte count from `MultipartFile.getSize()` as-is.
+ One canonical unit avoids ambiguity across API, DB, and UI.
- Frontend must implement formatting logic (bytes -> KB/MB/GB) and define display convention (1000 vs 1024).
- Existing/mock/seeded data must use byte values consistent with the `Long` byte contract.

## Diagram impact
- [ ] C1-C3 diagram updated
- [x] No diagram change needed (level 4 / code only)
