package com.cosforum.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "ok"),
    BAD_REQUEST(400, "bad request"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "not found"),
    CONFLICT(409, "conflict"),
    SERVER_ERROR(500, "server error"),
    VALIDATION_FAILED(422, "validation failed"),
    ACCOUNT_EXISTS(1001, "account already exists"),
    ACCOUNT_NOT_FOUND(1002, "account not found"),
    PASSWORD_INCORRECT(1003, "password incorrect"),
    ACCOUNT_DISABLED(1004, "account disabled"),
    SYSTEM_ERROR(5000, "system error");

    private final int code;
    private final String message;
}

