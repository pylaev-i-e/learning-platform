package ru.learningplatform.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.learningplatform.service.ApiException;

@RestControllerAdvice
public class ErrorHandler {
    record ErrorBody(int status, String message) {
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> business(ApiException ex) {
        return error(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ErrorBody> missingParameter(MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, "Отсутствует обязательный параметр " + ex.getParameterName());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ErrorBody> invalidId(HandlerMethodValidationException ex) {
        var issue = ex.getAllErrors().getFirst();
        if (issue instanceof FieldError field) {
            return error(HttpStatus.BAD_REQUEST, field.getField() + " — " + field.getDefaultMessage());
        }
        return error(HttpStatus.BAD_REQUEST, "Идентификатор должен быть положительным числом");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex) {
        var field = ex.getBindingResult().getFieldError();
        String message = field == null ? "Неверные значения полей" : field.getField() + " — " + field.getDefaultMessage();
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorBody> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "Неверный формат запроса, имя поля или тип значения");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> constraint() {
        return error(HttpStatus.CONFLICT, "Запись уже существует или на неё ссылаются другие записи");
    }

    private ResponseEntity<ErrorBody> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorBody(status.value(), message));
    }
}
