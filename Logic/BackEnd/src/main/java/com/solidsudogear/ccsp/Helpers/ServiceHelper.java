package com.solidsudogear.ccsp.Helpers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;

import org.apache.tika.Tika;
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

    //checks file size before processing it to the disk 
    public void detectFileSize(MultipartFile file){
        
        if (file.getSize() <= 0){
            throw new FileSizeException("ERROR: File is empty");
        }

        if (file.getSize() > systemConstants.MAX_BYTES){

            //throw new FileSizeException("ERROR: File exceeded the maximum size");

            // DELETE THIS : this supposed to be for testing only
            throw new FileSizeException("File exceeds the maximum size of " + systemConstants.MAX_BYTES+ " bytes, received " + file.getSize());
        }
    }

    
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

        // check if real file type content matches the one in the header 
        try (InputStream stream = file.getInputStream()) {

        String actualType = tika.detect(stream, file.getOriginalFilename()).toLowerCase();

    
        // check if header and real content type matches, if it doesnt it means it got missed with
        // check the bytes agree with what the client declared; a mismatch means the declared Content-Type is a lie, not a mistake
        if (!actualType.equalsIgnoreCase(rawContentType)) {
            throw new FileContentException("ERROR: File has invalid content");
        }

        if (!systemConstants.DETECTED_ALLOW_LIST.contains(actualType)) {
            throw new FileContentException("ERROR: File has invalid content");
        }

        }catch(IOException e){
            throw new FileContentException("ERROR: File has invalid content");
        }

    }
    
    
    // this method should check the whole file and validates it 
    // fixed: removed unnecessary `throws IOException` so callers (e.g. uploadingServiceImp) aren't forced to handle a checked exception that is never propagated
    public void validateFile(MultipartFile file) {

        // flow order is:
        // 1. check file name and extinsion
        // 2. check size 
        // 3. check content type
        // if all of these checks passed then it's good to go

        detectFileNameAndExtension(file);
        detectFileSize(file);
        detectFileContentType(file);

    } 

    //streaming file bytes to disk
    // receives the multipart file and returns the name it saved in 
    public String streamToDisk(MultipartFile file){ 

        // ----Getting things ready for copying part----

        Path folder = Paths.get(uploadDir);
        // declare a variable for a temp file
        // reason: to eliminate the risk when writing gets interrupted, so file is partially written and not deleted on failure
        Path temp;

        try{
            // create folder if missing
            Files.createDirectories(folder);

            // create a file with unique name
            temp = Files.createTempFile(folder, "upload-", ".part"); 
            
        }catch(IOException e){
            throw new FileStorageException("ERROR: Could not prepare the upload directory: " + e.getMessage());
        }

        // --- Copying part ---
        try{
            try(
                //read source
                InputStream inputStream = file.getInputStream();

                //destination u gonna write file into 
                OutputStream outputStream = Files.newOutputStream(temp);
            ){
                byte[] buffer = new byte[BufferSize];
                int bytesRead;

                //fills the buffer, saves the count and repeast until no data left
                while((bytesRead = inputStream.read(buffer)) != -1){

                    //writes only what just read 
                    outputStream.write(buffer, 0, bytesRead);
                }
            } // streams are closed here, before the move

            String name = UUID.randomUUID().toString(); // never use the client's name as a path

            //rename the file
            Files.move(temp, folder.resolve(name), StandardCopyOption.ATOMIC_MOVE);
            return name;

        }catch(IOException e){
            throw new FileStorageException("ERROR: Failed to store file: " + e.getMessage());
        }finally{
            try{
                Files.deleteIfExists(temp); // removes the partial file after a failure
            }catch(IOException ignored){
                // a failed cleanup must not hide the original error
            }
        }
}
}
