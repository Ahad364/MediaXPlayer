package com.mediax.player.data;
import androidx.annotation.*;
public final class Result<T> {
    public enum Status { LOADING, SUCCESS, ERROR }
    @NonNull private final Status status; @Nullable private final T data; @Nullable private final String errorMessage;
    private Result(@NonNull Status s, @Nullable T d, @Nullable String m) { status = s; data = d; errorMessage = m; }
    public static <T> Result<T> loading(@Nullable T d) { return new Result<>(Status.LOADING, d, null); }
    public static <T> Result<T> success(@NonNull T d) { return new Result<>(Status.SUCCESS, d, null); }
    public static <T> Result<T> error(@NonNull String m, @Nullable T d) { return new Result<>(Status.ERROR, d, m); }
    @NonNull public Status getStatus() { return status; }
    @Nullable public T getData() { return data; }
    @Nullable public String getErrorMessage() { return errorMessage; }
    public boolean isSuccess() { return status == Status.SUCCESS; }
    public boolean isError() { return status == Status.ERROR; }
    public boolean isLoading() { return status == Status.LOADING; }
}
