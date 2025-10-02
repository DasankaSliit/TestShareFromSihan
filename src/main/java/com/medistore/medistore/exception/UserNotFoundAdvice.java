package com.medistore.medistore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class UserNotFoundAdvice {
    @ResponseBody
    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> handler(UserNotFoundException ex) {
        Map<String, String> m = new HashMap<>();
        m.put("errorMessage", ex.getMessage());
        return m;
    }
}




