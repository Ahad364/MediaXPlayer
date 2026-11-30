package com.mediax.player.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Generic immutable wrapper representing Loading, Success, or Error states for MVVM LiveData.
 */
public final class Result<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR
    }

    @NonNull
    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final String errorMessage;

    private Result(@NonNull Status status, @Nullable T data, @Nullable String errorMessage) {
        this.status = status;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> Result<T> loading(@Nullable T partialData) {
        return new Result<>(Status.LOADING, partialData, null);
    }

    public static <T> Result<T> success(@NonNull T data) {
        return new Result<>(Status.SUCCESS, data, null);
    }

    public static <T> Result<T> error(@NonNull String message, @Nullable T fallbackData) {
        return new Result<>(Status.ERROR, fallbackData, message);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }
}
