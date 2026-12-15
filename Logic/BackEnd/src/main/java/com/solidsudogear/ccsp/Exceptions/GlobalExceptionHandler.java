package com.solidsudogear.ccsp.Exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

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

    @ExceptionHandler(FileValidationException.class)
    public ResponseEntity<String> handleFileValidation(FileValidationException e) {
    return ResponseEntity.badRequest().body(e.getMessage());
}
}