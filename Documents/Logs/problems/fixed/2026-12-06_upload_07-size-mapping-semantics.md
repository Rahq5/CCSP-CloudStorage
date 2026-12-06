# Project: CCSP-CloudStorage

# Tasks

## 1.1 File size mapping/semantics inconsistency

**Describe:** File size is represented/stored inconsistently across the upload flow.

> Intel:
- 1. `FileMetaData.size` and `FileDto.size` are `String` fields.
- 2. MultipartFile provides size in bytes (`getSize()`), and mapping is handled via ModelMapper.
- 3. Owner intent noted: size should be represented in MB or GB.

> Problem:

- 1.1. Entity/DTO store `size` as `String` while MultipartFile size is bytes; ModelMapper mapping + "MB/GB" intent can produce inconsistent stored values.

> Fix:

- 1.1. TBD (planned before first demo publish).

> Done:
- 1. Not done.
