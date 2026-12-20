package com.smartzone.controller;

import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Turns business exceptions thrown by services into a red message on the previous page.
 * Controllers that must re-show a form with field errors catch ValidationException themselves.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OperationNotAllowedException.class)
    public String notAllowed(OperationNotAllowedException e, HttpServletRequest request) {
        return back(request, e.getMessageKey());
    }

    @ExceptionHandler(ValidationException.class)
    public String invalid(ValidationException e, HttpServletRequest request) {
        return back(request, e.getErrors().values().stream().findFirst().orElse("error.generic"));
    }

    private String back(HttpServletRequest request, String messageKey) {
        FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
        flash.put("flash", messageKey);
        flash.put("flashType", "err");
        return Redirects.backTo(request.getHeader("Referer"), "/");
    }
}
