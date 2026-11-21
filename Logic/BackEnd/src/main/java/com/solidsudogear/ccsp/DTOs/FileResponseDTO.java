package com.solidsudogear.ccsp.DTOs;

import jakarta.persistence.Entity;
import lombok.Data;

@Data 
public class FileResponseDTO {
    

    private String fileName;
    private String contentType;
    private String size;
    private String filePath;
    private String description;

}
