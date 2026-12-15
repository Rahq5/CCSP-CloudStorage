package com.solidsudogear.ccsp.Helpers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.solidsudogear.ccsp.Exceptions.FileContentException;
import com.solidsudogear.ccsp.Exceptions.FileExtensionException;
import com.solidsudogear.ccsp.Exceptions.FileNameException;
import com.solidsudogear.ccsp.Exceptions.FileSizeException;
import com.solidsudogear.ccsp.Exceptions.FileStorageException;


@Component
public class ServiceHelper {
    
    @Value("${upload.dir}")
    private String uploadDir;

    @Value("${buffer.size.upload}")
    private int BufferSize;

    // injected so the extension, detected-type and size allow-lists are read at runtime instead of being hard-coded here
    @Autowired
    private SystemConstants systemConstants;

    // Tika reads the real file type from the bytes; one instance is thread-safe and reused across requests
    private final Tika tika = new Tika();

    public ServiceHelper serviceHelper(){
        return new ServiceHelper();
    }
    

    // checks filename and extension
    public void detectFileNameAndExtension(MultipartFile file){

        String filename = file.getOriginalFilename();

        // check if filename is empty,null or have special chars
        // FIX: "filename == null" is checked first because isBlank() throws NullPointerException on a null name
        if (filename == null || filename.isBlank() || filename.isEmpty() || !filename.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,254}")) {
            throw new FileNameException("ERROR: file name is invalid");
        }

        // checks for dot extinsion (e.g, .pdf .mp4) if not there means the filename doesnt have an extinsion
        int dot = filename.lastIndexOf(".");
        if (dot < 0) {
            throw new FileExtensionException("ERROR: file extension are missing");
        }

        

        // if the extension isnt allowed it would be rejected, also .PDF and .pdf is treated the same
        // FIX: substring(dot, 1) reversed the offsets and threw StringIndexOutOfBoundsException, so nothing below it could ever run
        String extension = filename.substring(dot).toLowerCase(Locale.ROOT);
        if(!systemConstants.ALLOWED_EXT.contains(extension)){
            throw new FileExtensionException("ERROR: file extension is not allowed");
        } 


    }


    // fixed: removed unnecessary `throws IOException` (IO errors are caught and converted to FileContentException below)
    public void detectFileContentType(MultipartFile file) {

        // to check here:
        //  1. if file type header is blank
        //  2. if mediatype has a wildcard 
        //  3. header if it malformed 
        //  4. if content isnt in allow list


        // check the header exists
        String rawContentType = file.getContentType();
        if (rawContentType == null || rawContentType.isBlank()) {
            throw new FileContentException("ERROR: File has invalid content");
        }

        try {
            // parse the header so parameters (charset, boundary) are stripped and only type/subtype remains
            MediaType declared = MediaType.parseMediaType(rawContentType);

            // check the header is a concrete type; "image/*" and "*/*" are syntactically valid but claim nothing about the file
            if (declared.isWildcardType() || declared.isWildcardSubtype()) {
                throw new FileContentException("ERROR: File has invalid content");
            }

           
        } catch (InvalidMediaTypeException e) {
            // protects from garbage header values (";;;", empty parameters) that would otherwise be carried into the detection step
            throw new FileContentException("ERROR: File has invalid content");
        }

        // check if real file type content is in allow list
        try (InputStream stream = file.getInputStream()) {

        String actualType = tika.detect(stream, file.getOriginalFilename()).toLowerCase();

        if (!systemConstants.DETECTED_ALLOW_LIST.contains(actualType)) {
            throw new FileContentException("ERROR: File has invalid content");
        }

        // check if header and real content type matches, if it doesnt it means it got missed with
        // check the bytes agree with what the client declared; a mismatch means the declared Content-Type is a lie, not a mistake
        if (!actualType.equalsIgnoreCase(rawContentType)) {
            throw new FileContentException("ERROR: File has invalid content");
        }

        }catch(IOException e){
            throw new FileContentException("ERROR: File has invalid content");
        }


    }
    
    
    // this method should check the whole file and validates it 
    // fixed: removed unnecessary `throws IOException` so callers (e.g. uploadingServiceImp) aren't forced to handle a checked exception that is never propagated
    public void validateFile(MultipartFile file) {

        detectFileContentType(file);
        detectFileNameAndExtension(file);
        
        /*
        Exceptions used:
        - FileNameException
        - FileExtinsionException
        - FileContentExcepion
        - FileSizeException


        ##########################################################
        validations list

        filename:
        - must match ^[A-Za-z0-9][A-Za-z0-9._-]{0,100}$   ->  system throws FileNameException #DONE
        - if file name has a null or empty value, system throws FileNameException #DONE
        - if file name has an extinsion out of allow-list, system throws FileExtinsionException #DONE
        - if file name has a leading dot like ".record" is rejected, system should throw FileNameException #DONE
        - extension = substring after the LAST dot, lower-cased, must be in EXT_ALLOW_LIST, if not in list throw FileExtinsionException #DONE
        - if file name has double extensions like (records.pdf.exe), throws FileExtensionException #DONE

        content-type:
        - wildcard type or subtype -> FileContentException

        - header should be checked if they were malformed, system throws FileContentExcepion
            - null -> FileContentException            (MediaType.parseMediaType(null) throws IllegalArgumentException)
            - malformed -> FileContentException       (InvalidMediaTypeException)
            
        - real file type should be detected and checked if if in allow list         #DONE
            - detected = Tika.detect(stream, name)
            - detected not in DETECTED_ALLOW_LIST -> FileContentException   (unknown => application/octet-stream => rejected)
            - detected != declaredType (lower-cased) -> FileContentException
        

        size: 
        - size should be between 0 and MAX-SIZE 
            - size <= 0 -> FileSizeException
            - size > MAX_SIZE (per purpose, long) -> FileSizeException
            - global gate is spring.servlet.multipart.max-file-size / max-request-size; this code does NOT run when those are crossed
            - @ExceptionHandler(MultipartException.class) -> 413, otherwise the client gets 500


        */

        // // ##########################################################
        // // size validation

        // // check the part is not empty; 0 bytes passes every "<= MAX" comparison and would be stored as a useless row
        // if (file.getSize() <= 0) {
        //     throw new FileSizeException("File is empty");
        // }

        // // check the part does not exceed the per-file cap; long is used because a size can pass Integer.MAX_VALUE
        // // NOTE: the global gate is spring.servlet.multipart.max-file-size / max-request-size, which rejects before this method is entered
        // if (file.getSize() > systemConstants.MAX_BYTES) {
        //     throw new FileSizeException("File exceeds the maximum size of " + systemConstants.MAX_BYTES
        //             + " bytes, received " + file.getSize());
        // }

        
    } 

    // this detects the real file contwnt and compare it to the allow list , only triggers exceptions if something wrong

     // streaming files bytes to disk
    public void streamToDisk(MultipartFile file){

        // to make the path in order to select the path of outputStream
        Path filePath = Paths.get(uploadDir +File.separator+file.getOriginalFilename());

        try{
            if(filePath.getParent() != null){
            Files.createDirectories(filePath.getParent());
        }
        }catch(IOException e){
            throw new FileStorageException("Could not create the directory where the uploaded files will be stored.");
        }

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
            throw new FileStorageException("Failed to store file: " + e.getMessage());
 
        }
    }
   
}
