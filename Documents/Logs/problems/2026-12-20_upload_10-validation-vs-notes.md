# Project: CCSP-CloudStorage

# Tasks

## 1.1 Validation notes vs implemented code (audit 2026-12-20)

**Describe:** Differences between the `#DONE` validation list pasted in the discussion and the behaviour actually present in `ServiceHelper.java`.

> Intel:
- 1. `ServiceHelper.java:58` uses regex `[A-Za-z0-9][A-Za-z0-9._-]{0,254}`; the note says `{0,100}`.
- 2. `ServiceHelper.java:63-75` takes the substring after the last dot and checks `ALLOWED_EXT`. `records.pdf.exe` is rejected only because `.exe` is not in the allow-list; `a.pdf.txt` passes when both extensions are allow-listed.
- 3. `ServiceHelper.java:99` parses `MediaType declared`, but line 123 compares `rawContentType` (which can contain `; charset=...`) with `actualType`, so the parsed value is unused in the comparison.
- 4. `ServiceHelper.java:115` calls `.toLowerCase()` without `Locale.ROOT` on the Tika result.
- 5. `ServiceHelper.java:139-140` runs `detectFileContentType` before `detectFileNameAndExtension`; the documented list orders filename first.
- 6. The note uses `FileExtinsionException` / `FileContentExcepion`; the real classes are `FileExtensionException` and `FileContentException`.
- 7. The note says `MediaType.parseMediaType(null)` throws `IllegalArgumentException`; `ServiceHelper.java:93` guards null first, so that path is unreachable.

> Problem:
- 1.1. Filename length limit is 254 in code, 100 in the spec — the `#DONE` claim is inaccurate.
- 1.2. The double-extension rule is a side effect of the allow-list, not an explicit check; allow-listed double extensions are accepted.
- 1.3. A declared type with parameters (for example `application/pdf; charset=binary`) is rejected even when the detected type matches.
- 1.4. Detected type lower-casing is locale-sensitive.
- 1.5. Validation order differs from the documented order.
- 1.6. Exception-class typos in the notes make `#DONE` tracking ambiguous.

> Fix:
- 1.1. TBD — align code or spec; no change made during this audit.
- 1.2. TBD — add an explicit check if the rule is required.
- 1.3. TBD — compare against the parsed `declared` type instead of the raw header.
- 1.4. TBD — use `Locale.ROOT`.
- 1.5. TBD — reorder if the documented order matters.
- 1.6. TBD — correct the note.

> Done:
- 1. Not done. Audit only; no files under `Logic/BackEnd` were modified.
