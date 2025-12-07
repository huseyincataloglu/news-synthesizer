package com.newsai.news_synthezier.restcontrolleradvice;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@org.springframework.web.bind.annotation.RestControllerAdvice
public class RestControllerAdvice {


    @ExceptionHandler(UploadVideoException.class)
    public ResponseEntity<?> handleUploadVideoExc(UploadVideoException ex){

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());



    }

    @ExceptionHandler(UrlValidationException.class)
    public ResponseEntity<?> handleUrlValidation(UrlValidationException ex){

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());



    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(error.getField(), error.getDefaultMessage())
                );

        return ResponseEntity
                .badRequest()
                .body(errors);
    }





}
