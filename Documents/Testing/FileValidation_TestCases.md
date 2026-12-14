# File Validation Test Cases (`ServiceHelper.validateFile`)

Purpose: manual test cases for file upload validation.  
How to use: do the "Input / Action", then write what actually happened in "Actual result (you fill)".

Notes:
- `MAX_BYTES = 52428800` (50 MB).
- "Reject" means the system throws the named exception and stops the upload.

## Filename

| TC ID | Area | Input / Action | Expected system result | Actual result (you fill) |
|---|---|---|---|---|
| FN-01 | Filename | Upload a file with a normal name: `report.pdf` | Accept (filename passes this check) |  |
| FN-02 | Filename | Upload a file where the filename is empty (`""`) | Reject with `FileNameException` |  |
| FN-03 | Filename | Upload a file where the filename is only spaces (`"   "`) | Reject with `FileNameException` |  |
| FN-04 | Filename | Upload a file where the filename is missing (null filename) | Reject with `FileNameException` |  |
| FN-05 | Filename | Upload a file with a special character not allowed, e.g. `my report.pdf` (space) | Reject with `FileNameException` |  |
| FN-06 | Filename | Upload a file with a special character not allowed, e.g. `report#1.pdf` | Reject with `FileNameException` |  |
| FN-07 | Filename | Upload a file with a path character in the name, e.g. `../report.pdf` | Reject with `FileNameException` |  |
| FN-08 | Filename | Upload a file whose name starts with a dot, e.g. `.report.pdf` | Reject with `FileNameException` |  |
| FN-09 | Filename | Upload a file with no extension, e.g. `report` | Reject with `FileExtinsionException` |  |
| FN-10 | Filename | Upload a file with an extension not in the allow-list, e.g. `virus.exe` | Reject with `FileExtinsionException` |  |
| FN-11 | Filename | Upload a file with double extension where the last one is not allowed, e.g. `records.pdf.exe` | Reject with `FileExtinsionException` |  |
| FN-12 | Filename | Upload a file with an allowed extension in upper case, e.g. `REPORT.PDF` | Accept (extension check treats `.PDF` same as `.pdf`) |  |

## Content-Type (header)

| TC ID | Area | Input / Action | Expected system result | Actual result (you fill) |
|---|---|---|---|---|
| CT-01 | Content-Type | Upload a normal PDF and let the client send `Content-Type: application/pdf` | Accept (header is valid) |  |
| CT-02 | Content-Type | Upload a file but the part has no `Content-Type` header (null) | Reject with `FileContentException` ("File has no Content-Type header") |  |
| CT-03 | Content-Type | Upload a file but the `Content-Type` header is empty/blank | Reject with `FileContentException` ("File has no Content-Type header") |  |
| CT-04 | Content-Type | Upload a file with a broken/malformed `Content-Type` header, e.g. `;;;` | Reject with `FileContentException` ("Malformed Content-Type header...") |  |
| CT-05 | Content-Type | Upload a file with a wildcard `Content-Type`, e.g. `image/*` | Reject with `FileContentException` ("Content-Type is a wildcard...") |  |
| CT-06 | Content-Type | Upload a file with a wildcard `Content-Type`, e.g. `*/*` | Reject with `FileContentException` ("Content-Type is a wildcard...") |  |

## Size

| TC ID | Area | Input / Action | Expected system result | Actual result (you fill) |
|---|---|---|---|---|
| SZ-01 | Size | Upload a normal file with size greater than 0 and less than 50 MB | Accept (size passes this check) |  |
| SZ-02 | Size | Upload an empty file (0 bytes) | Reject with `FileSizeException` ("File is empty") |  |
| SZ-03 | Size | Upload a file larger than 50 MB (`52428800` bytes), e.g. 51 MB | Reject with `FileSizeException` ("File exceeds the maximum size...") |  |
| SZ-04 | Size | Upload a file exactly `52428800` bytes (50 MB) | Accept (size is not greater than MAX_BYTES) |  |

## Content (real bytes)

| TC ID | Area | Input / Action | Expected system result | Actual result (you fill) |
|---|---|---|---|---|
| CN-01 | Content | Upload a real PNG file named `photo.png` with `Content-Type: image/png` | Accept (detected type is allowed and matches declared type) |  |
| CN-02 | Content | Upload a real PDF file named `doc.pdf` with `Content-Type: application/pdf` | Accept (detected type is allowed and matches declared type) |  |
| CN-03 | Content | Upload a file whose real bytes are not an allowed type (unknown/random bytes) with a name like `file.bin` and a declared type | Reject with `FileContentException` ("File content is not an allowed type...") |  |
| CN-04 | Content | Upload a text/JSP file but rename it to `photo.png` and send `Content-Type: image/png` | Reject with `FileContentException` ("Declared type ... does not match detected type ...") |  |
| CN-05 | Content | Upload a real PNG file but send `Content-Type: application/pdf` | Reject with `FileContentException` ("Declared type ... does not match detected type ...") |  |
| CN-06 | Content | Upload a real `.exe`/unknown binary but name it `report.pdf` and send `Content-Type: application/pdf` | Reject with `FileContentException` (detected type not allowed or mismatch) |  |

## End-to-end (full flow)

| TC ID | Area | Input / Action | Expected system result | Actual result (you fill) |
|---|---|---|---|---|
| E2E-01 | End-to-end | Upload a valid small PDF (`report.pdf`, real PDF bytes, `Content-Type: application/pdf`, size > 0) | Upload succeeds |  |
| E2E-02 | End-to-end | Upload a valid small PNG (`photo.png`, real PNG bytes, `Content-Type: image/png`, size > 0) | Upload succeeds |  |
| E2E-03 | End-to-end | Upload a file that is too large (over server limit set by `spring.servlet.multipart.max-file-size` / `max-request-size`) | Request is rejected before `validateFile` runs (global multipart gate) |  |
