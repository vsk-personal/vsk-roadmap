package com.vsk.roadmap.common;

import com.vsk.roadmap.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<ApiError> notFound(NoSuchElementException ex,HttpServletRequest req){
    return response(HttpStatus.NOT_FOUND,ex.getMessage(),req);
  }
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiError> badRequest(IllegalArgumentException ex,HttpServletRequest req){
    return response(HttpStatus.BAD_REQUEST,ex.getMessage(),req);
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex,HttpServletRequest req){
    String message=ex.getBindingResult().getFieldErrors().stream()
      .map(e->e.getField()+": "+e.getDefaultMessage()).collect(Collectors.joining("; "));
    return response(HttpStatus.BAD_REQUEST,message,req);
  }
  private ResponseEntity<ApiError> response(HttpStatus status,String msg,HttpServletRequest req){
    return ResponseEntity.status(status).body(new ApiError(Instant.now(),status.value(),status.getReasonPhrase(),msg,req.getRequestURI()));
  }
}
