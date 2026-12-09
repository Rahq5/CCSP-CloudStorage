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

    private SystemConstants systemConstants;




    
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
        if (filename.isBlank() || filename.isEmpty() || !filename.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,254}")) {
            // throw FileNameException;
            System.out.println("First Line ERROR: "+filename);
        }

        // checks for dot extinsion (e.g, .pdf .mp4) if not there means the filename doesnt have an extinsion
        int dot = filename.lastIndexOf(".");
        if (dot < 0) {
            //throw FileExtinsionException
        }

        

        // if the extension isnt allowed it would be rejected, also .PDF and .pdf is treated the same
        String extension = filename.substring(dot,1);
        if(!systemConstants.ALLOWED_EXT.contains(extension)){
            // throw FileExtinsionException 
        } 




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
