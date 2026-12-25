package com.warehouseos.shared.api;

public class WosException extends RuntimeException {

    private final WosErrorCode errorCode;

    public WosException(WosErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }

    public WosErrorCode getErrorCode() {
        return errorCode;
    }
}
