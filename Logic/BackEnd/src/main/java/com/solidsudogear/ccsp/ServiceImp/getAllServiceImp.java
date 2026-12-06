package com.solidsudogear.ccsp.ServiceImp;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.solidsudogear.ccsp.DTOs.FileResponseDTO;
import com.solidsudogear.ccsp.Entity.FileMetaData;
import com.solidsudogear.ccsp.Repositories.FileRepo;
import com.solidsudogear.ccsp.Service.GetAllFiles;



@Service 
public class getAllServiceImp implements GetAllFiles{

    @Autowired 
    private FileRepo fileRepo;
    
    @Autowired 
    private ModelMapper modelMapper;



    public getAllServiceImp(FileRepo fileRepo, ModelMapper modelMapper) {
        this.fileRepo = fileRepo;
        this.modelMapper = modelMapper;
    }

    /*
    
    the retrived data are FileMetaData and u want to map it ot FileResponseDTO

    so first you gonna make a loop that takes type file from FileMetaData 
    and map it to FileResponse then add it to the list 
    

    LOOP :
    for each FileMetaData object in the filesDB , map to fileResponseDTO then add it to fileList
    */ 
     

    @Override
    public List<FileResponseDTO> getFiles() {
        
        //make a holder for the returned list
        List<FileResponseDTO> filesList = new ArrayList<>();

        //get all files from the database
        List<FileMetaData> filesDB = fileRepo.findAll();
        
        for (FileMetaData file : filesDB){

            filesList.add(modelMapper.map(file, FileResponseDTO.class));

        }

        return filesList;
    }
    
}
