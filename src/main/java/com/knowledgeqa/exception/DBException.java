package com.knowledgeqa.exception;

public class DBException extends RuntimeException {
    
    private int code;
    
    public DBException(String message) {
        super(message);
        this.code = 500;
    }
    
    public DBException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }
    
    public DBException(String message, int code) {
        super(message);
        this.code = code;
    }
    
    public int getCode() {
        return code;
    }
}