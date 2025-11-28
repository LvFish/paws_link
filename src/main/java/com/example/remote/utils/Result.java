package com.example.remote.utils;

public class Result {
    public static <T> ResponseVO<T> success(T data) {
        return new ResponseVO<>(data);
    }

    public static <T> ResponseVO<T> error(String msg, Integer code) {
        return new ResponseVO<>(code, msg);
    }

}

