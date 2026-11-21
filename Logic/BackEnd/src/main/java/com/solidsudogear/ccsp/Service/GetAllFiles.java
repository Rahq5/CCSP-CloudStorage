package com.solidsudogear.ccsp.Service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.solidsudogear.ccsp.DTOs.FileResponseDTO;

@Service 
public interface GetAllFiles {

    List<FileResponseDTO> getFiles(); 
} 
