package com.entity;

public class Result<T> {
    private final Integer code;
    private final String message;
    private final T data;

    public Result(int code, String message, T data ) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    public Result(int code, String message) {
        this.code = code;
        this.message = message;
        this.data = null;
    }

    public Result(T data) {
        this.code = 200;
        this.message = "操作成功";
        this.data = data;
    }
}
