package com.solidsudogear.ccsp.Helpers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.solidsudogear.ccsp.Exceptions.FileStorageException;


@Component
public class ServiceHelper {
    
    @Value("${upload.dir}")
    private String uploadDir;

    @Value("${buffer.size.upload}")
    private int BufferSize;


    
    public ServiceHelper serviceHelper(){
        return new ServiceHelper();
    }
    

    // MARKED TO UPGRADE TO "validateFile" 
    // this method should check the whole file and validates it 
    public boolean validateFile(MultipartFile file){
        /*
        validations list

        filename:
        - if file name has a char out of the allow-list, system throws FileNameException
        - if file name has a null or empty value, system throws FileNameException
        - if file name has an extinsion out of allow-list, system throws FileExtinsionException
        - if file name has a leading dot like ".record" is rejected, system should throw FileNameException

        content-type:
        - header should be checked if they were malformed, system throws FileContentExcepion

        size: 
        - size should be between 0 and MAX-SIZE 
        */

        /*
    validations list

    filename:
    - null or empty -> FileNameException
    - must match ^[A-Za-z0-9][A-Za-z0-9._-]{0,100}$   (first char alnum => blocks .htaccess, .., /, \, NUL, CRLF, RTL)
    - byte length <= 255 (ext4 limit is bytes, not chars)
    - extension = substring after the LAST dot, lower-cased, must be in EXT_ALLOW_LIST

    content-type:
    - null -> FileContentException            (MediaType.parseMediaType(null) throws IllegalArgumentException)
    - malformed -> FileContentException       (InvalidMediaTypeException)
    - wildcard type or subtype -> FileContentException
    - value is a CLAIM only: it is never stored, never echoed back, never allow-listed on its own

    content:
    - detected = Tika.detect(stream, name)
    - detected not in DETECTED_ALLOW_LIST -> FileContentException   (unknown => application/octet-stream => rejected)
    - detected != declaredType (lower-cased) -> FileContentException

    size:
    - size <= 0 -> FileSizeException
    - size > MAX_SIZE (per purpose, long) -> FileSizeException
    - global gate is spring.servlet.multipart.max-file-size / max-request-size; this code does NOT run when those are crossed
    - @ExceptionHandler(MultipartException.class) -> 413, otherwise the client gets 500

    */


    } 

     // streaming files bytes to disk
    public void streamToDisk(MultipartFile file){

        // to make the path in order to select the path of outputStream
        Path filePath = Paths.get(uploadDir +File.separator+file.getOriginalFilename());

        try(
            // establish stream input to the received file and output to destination
            InputStream inputStream = file.getInputStream();
            OutputStream outputStream = Files.newOutputStream(filePath, StandardOpenOption.CREATE);

        ){
            // declare the byte counter and loop of reading the bytes
            byte[] Buffer = new byte[BufferSize];
            int bytesRead; 

            while((bytesRead = inputStream.read(Buffer) ) !=-1 ){
                outputStream.write(Buffer, 0, bytesRead);
            }

        } catch(IOException e){
            throw new FileStorageException("Failed to store file: " + e.getMessage(), e);
 
        }
    }
   
}
