package com.gestiondepenses.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Format unique des erreurs renvoyées par l'API. */
public record ErreurResponse(int status, String message, Map<String, String> erreurs, LocalDateTime date) {

    public static ErreurResponse de(int status, String message) {
        return new ErreurResponse(status, message, Map.of(), LocalDateTime.now());
    }
}
