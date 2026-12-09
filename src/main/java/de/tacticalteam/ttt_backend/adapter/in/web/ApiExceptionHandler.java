package de.tacticalteam.ttt_backend.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    ProblemDetail upstreamFailure(RestClientException e) {
        if (e instanceof RestClientResponseException response) {
            log.warn("Upstream request failed with status {}", response.getStatusCode().value());
        } else {
            log.warn("Upstream request failed: {}", e.getClass().getSimpleName());
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Upstream service unavailable");
    }
}
