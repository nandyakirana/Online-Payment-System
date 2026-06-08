package com.dansmultipro.ops.handler;

import com.dansmultipro.ops.dto.ErrorResponseDto;
import com.dansmultipro.ops.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
@RestControllerAdvice
public class ErrorHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto<List<String>>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex){
        var errors = ex.getBindingResult().getAllErrors().stream()
                .map((ObjectError oe) -> oe.getDefaultMessage())
                .toList();
        return new ResponseEntity<>(new ErrorResponseDto<>(errors), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto<String>> handlerNotFound(
            NotFoundException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateDataException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleDuplicateData(
            DuplicateDataException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadParameterException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleBadParameter(
            BadParameterException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DeleteNotAllowedException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleDeleteNotAllowed(
            DeleteNotAllowedException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidFormatException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleInvalidFormat(
            InvalidFormatException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DataIntegrationException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleDataIntegration(
            DataIntegrationException ex){
        return new ResponseEntity<>(new ErrorResponseDto<>(ex.getMessage()),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto<String>> hanldeMethodNotSupported(){
        return new ResponseEntity<>(new ErrorResponseDto<>("HTTP method not allowed"),
                HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleUnsupportMediaType(){
        return new ResponseEntity<>(new ErrorResponseDto<>("Content-type must be JSON"),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleMessageNotReadable(){
        return new ResponseEntity<>(new ErrorResponseDto<>("Invalid request format, JSON required"),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleNoResourceFoundException(){
        return new ResponseEntity<>(new ErrorResponseDto<>("Resource not found"),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserIsActiveException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleUserIsActive(){
        return new ResponseEntity<>(new ErrorResponseDto<>("User is active"), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidCodeException.class)
    public ResponseEntity<ErrorResponseDto<String>> handleInvalidCode(){
        return new ResponseEntity<>(new ErrorResponseDto<>("Invalid Verification Code"), HttpStatus.BAD_REQUEST);
    }
}
