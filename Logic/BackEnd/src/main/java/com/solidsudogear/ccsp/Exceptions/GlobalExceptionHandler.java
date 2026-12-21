package com.solidsudogear.ccsp.Exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@ControllerAdvice
public class GlobalExceptionHandler {

    // @ExceptionHandler(EmptyFileException.class)
    // public ResponseEntity<String> handleEmptyFile(EmptyFileException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }

    // @ExceptionHandler(FileStorageException.class)
    // public ResponseEntity<String> handleFileStorage(FileStorageException e) {
    //     return ResponseEntity.internalServerError().body(e.getMessage());
    // }

    // // the request reached the server but the file content or its declared type was rejected -> caller's fault
    // @ExceptionHandler(FileContentException.class)
    // public ResponseEntity<String> handleFileContent(FileContentException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }

    // // the request reached the server but the file size was rejected -> caller's fault
    // @ExceptionHandler(FileSizeException.class)
    // public ResponseEntity<String> handleFileSize(FileSizeException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }

    // @ExceptionHandler(FileNameException.class)
    // public ResponseEntity<String> handleFileName(FileNameException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }

    // @ExceptionHandler(FileExtensionException.class)
    // public ResponseEntity<String> handleFileExtension(FileExtensionException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }

    // framework gate rejected the body before the controller ran
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleFrameworkSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body("File exceeds the maximum allowed upload size");
    }

    // our own 50 MiB cap
    @ExceptionHandler(FileSizeException.class)
    public ResponseEntity<String> handleAppSize(FileSizeException e) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(e.getMessage());
    }

    // disk/DB failure is a server fault, not a client fault; hide the message (it may contain a path)
    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<String> handleStorage(FileStorageException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("File storage failed");
    }

    // malformed multipart body that is NOT a size problem -> 400
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<String> handleMultipart(MultipartException e) {
        return ResponseEntity.badRequest().body("Invalid multipart request");
    }
    @ExceptionHandler(FileValidationException.class)
    public ResponseEntity<String> handleFileValidation(FileValidationException e) {
    return ResponseEntity.badRequest().body(e.getMessage());
}
}