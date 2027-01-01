package com.dramatime.backend.exception;

import com.dramatime.backend.genre.DuplicateGenreSlugException;
import com.dramatime.backend.genre.GenreNotFoundException;
import com.dramatime.backend.genre.GenreTranslationNotFoundException;
import com.dramatime.backend.genre.ProductionGenreAssociationNotFoundException;
import com.dramatime.backend.person.PersonNotFoundException;
import com.dramatime.backend.person.PersonTranslationNotFoundException;
import com.dramatime.backend.person.ProductionCreditNotFoundException;
import com.dramatime.backend.production.ProductionNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.dramatime.backend.network.NetworkNotFoundException;
import com.dramatime.backend.network.NetworkTranslationNotFoundException;
import com.dramatime.backend.season.SeasonNotFoundException;
import com.dramatime.backend.episode.EpisodeNotFoundException;
import com.dramatime.backend.news.NewsNotFoundException;
import com.dramatime.backend.news.NewsTranslationNotFoundException;
import com.dramatime.backend.news.ProductionNewsNotFoundException;
import com.dramatime.backend.rating.RatingNotFoundException;

import com.dramatime.backend.production.ProductionTranslationNotFoundException;


import java.util.HashMap;
import java.util.Map;

import com.dramatime.backend.media.MediaAssetNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductionNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductionNotFound(
            ProductionNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(ProductionTranslationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductionTranslationNotFound(
            ProductionTranslationNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(error.getField(), error.getDefaultMessage())
                );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "status", "BAD_REQUEST",
                        "message", "Validation failed",
                        "errors", errors
                ));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, String>> handleMethodValidation(
            HandlerMethodValidationException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "status", "BAD_REQUEST",
                        "message", "Invalid request parameters"
                ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "status", "BAD_REQUEST",
                        "message", "Invalid value for parameter: "
                                + exception.getName()
                ));
    }

    @ExceptionHandler(PersonNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePersonNotFound(
            PersonNotFoundException ex
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(PersonTranslationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePersonTranslationNotFound(
            PersonTranslationNotFoundException ex
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ProductionCreditNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductionCreditNotFound(
            ProductionCreditNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException ex) {

        Map<String, Object> body = new HashMap<>();
        body.put("status", 400);
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(GenreNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleGenreNotFound(
            GenreNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(GenreTranslationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleGenreTranslationNotFound(
            GenreTranslationNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(DuplicateGenreSlugException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateGenreSlug(
            DuplicateGenreSlugException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "status", "409",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(ProductionGenreAssociationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductionGenreAssociationNotFound(
            ProductionGenreAssociationNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "404",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(NetworkNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNetworkNotFound(
            NetworkNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(NetworkTranslationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNetworkTranslationNotFound(
            NetworkTranslationNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }
    @ExceptionHandler(SeasonNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleSeasonNotFound(
            SeasonNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(EpisodeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEpisodeNotFound(
            EpisodeNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(NewsNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNewsNotFound(
            NewsNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(NewsTranslationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNewsTranslationNotFound(
            NewsTranslationNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(ProductionNewsNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductionNewsNotFound(
            ProductionNewsNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(RatingNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRatingNotFound(
            RatingNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }

    @ExceptionHandler(MediaAssetNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleMediaAssetNotFound(
            MediaAssetNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "NOT_FOUND",
                        "message", exception.getMessage()
                ));
    }
}