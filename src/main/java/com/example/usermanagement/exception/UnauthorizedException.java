package com.example.usermanagement.exception;
import com.example.usermanagement.dto.*;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}