package com.solidsudogear.ccsp.DTOs;

import jakarta.persistence.Entity;
import lombok.Data;

@Data 
public class FileResponseDTO {
    

    private String fileName;
    private String contentType;
    private Long size;
    private String description;
    //private String path; // this should show the path on the drive and not the server!!
    //private String Owner; // this should imply the user owns this file

}
