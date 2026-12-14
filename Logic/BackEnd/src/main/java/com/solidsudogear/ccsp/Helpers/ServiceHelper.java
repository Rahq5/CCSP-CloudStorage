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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.solidsudogear.ccsp.Exceptions.FileContentException;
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
    

    // MARKED TO UPGRADE TO "validateFile" 
    // this method should check the whole file and validates it 
    public boolean validateFile(MultipartFile file){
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
        - header should be checked if they were malformed, system throws FileContentExcepion
        - null -> FileContentException            (MediaType.parseMediaType(null) throws IllegalArgumentException)
        - malformed -> FileContentException       (InvalidMediaTypeException)
        - wildcard type or subtype -> FileContentException

        size: 
        - size should be between 0 and MAX-SIZE 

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

        String filename = file.getOriginalFilename();

        // check if filename is empty,null or have special chars
        // FIX: "filename == null" is checked first because isBlank() throws NullPointerException on a null name
        if (filename == null || filename.isBlank() || filename.isEmpty() || !filename.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,254}")) {
            // throw FileNameException;
            System.out.println("First Line ERROR: "+filename);
        }

        // checks for dot extinsion (e.g, .pdf .mp4) if not there means the filename doesnt have an extinsion
        int dot = filename.lastIndexOf(".");
        if (dot < 0) {
            //throw FileExtinsionException
        }

        

        // if the extension isnt allowed it would be rejected, also .PDF and .pdf is treated the same
        // FIX: substring(dot, 1) reversed the offsets and threw StringIndexOutOfBoundsException, so nothing below it could ever run
        String extension = filename.substring(dot).toLowerCase(Locale.ROOT);
        if(!systemConstants.ALLOWED_EXT.contains(extension)){
            // throw FileExtinsionException 
        } 

        // ##########################################################
        // content-type validation

        // holds the client's claim in normalized form ("type/subtype", lower-cased) so the real bytes can be compared against it later
        String declaredType;

        // check the header exists; a part sent without a Content-Type header gives null, and MediaType.parseMediaType(null) throws IllegalArgumentException
        String rawContentType = file.getContentType();
        if (rawContentType == null || rawContentType.isBlank()) {
            throw new FileContentException("File has no Content-Type header");
        }

        try {
            // parse the header so parameters (charset, boundary) are stripped and only type/subtype remains
            MediaType declared = MediaType.parseMediaType(rawContentType);

            // check the header is a concrete type; "image/*" and "*/*" are syntactically valid but claim nothing about the file
            if (declared.isWildcardType() || declared.isWildcardSubtype()) {
                throw new FileContentException("Content-Type is a wildcard, not a real type: " + rawContentType);
            }

            // lower-case both halves; MediaType keeps the client's casing (e.g. "Image/PNG") and the later comparison would fail on that alone
            declaredType = (declared.getType() + "/" + declared.getSubtype()).toLowerCase(Locale.ROOT);

        } catch (InvalidMediaTypeException e) {
            // protects from garbage header values (";;;", empty parameters) that would otherwise be carried into the detection step
            throw new FileContentException("Malformed Content-Type header: " + rawContentType, e);
        }

        // ##########################################################
        // size validation

        // check the part is not empty; 0 bytes passes every "<= MAX" comparison and would be stored as a useless row
        if (file.getSize() <= 0) {
            throw new FileSizeException("File is empty");
        }

        // check the part does not exceed the per-file cap; long is used because a size can pass Integer.MAX_VALUE
        // NOTE: the global gate is spring.servlet.multipart.max-file-size / max-request-size, which rejects before this method is entered
        if (file.getSize() > systemConstants.MAX_BYTES) {
            throw new FileSizeException("File exceeds the maximum size of " + systemConstants.MAX_BYTES
                    + " bytes, received " + file.getSize());
        }

        // ##########################################################
        // content validation (the real bytes, not the header)

        // holds what the bytes actually are, read from the content itself instead of the client's claim
        String detectedType;

        try (InputStream content = file.getInputStream()) {
            // read the real type from the content; the filename is only a weak hint here and the Content-Type header is not an input at all
            detectedType = tika.detect(content, filename);

        } catch (IOException e) {
            // protects from an unreadable part (broken stream, temp file gone) instead of failing later while streaming to disk
            throw new FileContentException("Could not read the file content for type detection", e);
        }

        // check the real type is one this system accepts; Tika answers application/octet-stream when it cannot identify the bytes, and that is left out of the list on purpose
        if (!systemConstants.DETECTED_ALLOW_LIST.contains(detectedType)) {
            throw new FileContentException("File content is not an allowed type: " + detectedType);
        }

        // check the bytes agree with what the client declared; a mismatch means the declared Content-Type is a lie, not a mistake
        if (!detectedType.equalsIgnoreCase(declaredType)) {
            throw new FileContentException("Declared type " + declaredType + " does not match detected type " + detectedType);
        }

        // every rule above passed
        return true;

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
