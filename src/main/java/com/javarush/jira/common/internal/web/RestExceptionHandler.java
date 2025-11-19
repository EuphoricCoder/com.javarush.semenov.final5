package com.javarush.jira.common.internal.web;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice(annotations = RestController.class)
@AllArgsConstructor
public class RestExceptionHandler extends BasicExceptionHandler {

    @ExceptionHandler(BindException.class)
    public ProblemDetail bindException(BindException ex, HttpServletRequest request) {
        return processException(ex, request,
                (e, type, msg, r) -> {
                    ProblemDetail pd = createProblemDetail(ex, type.status, msg);
                    pd.setProperty("invalid_params", errorMessageHandler.getErrorMap(ex.getBindingResult()));
                    return pd;
                });
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail exception(Exception ex, HttpServletRequest request) {
        return processException(ex, request,
                (e, type, msg, r) -> createProblemDetail(e, type.status, msg));
    }

    protected ProblemDetail createProblemDetail(Exception ex, HttpStatusCode status, String defaultDetail) {
        ErrorResponse.Builder builder = ErrorResponse.builder(ex, status, defaultDetail);
        return builder.build().updateAndGetBody(errorMessageHandler.getMessageSource(), LocaleContextHolder.getLocale());
    }
}
