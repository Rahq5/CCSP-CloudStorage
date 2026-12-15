package com.solidsudogear.ccsp.Exceptions;

public abstract class FileValidationException extends RuntimeException{

    protected FileValidationException(String message){
        super(message);
    }
    
}
