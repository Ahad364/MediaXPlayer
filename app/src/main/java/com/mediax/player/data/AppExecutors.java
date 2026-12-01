package com.mediax.player.data;
import android.os.*;
import androidx.annotation.NonNull;
import java.util.concurrent.*;
public final class AppExecutors {
    private static volatile AppExecutors instance;
    private final ExecutorService diskIO, mediaScanIO, networkIO; private final Executor mainThread;
    private AppExecutors() { diskIO = Executors.newSingleThreadExecutor(); mediaScanIO = Executors.newFixedThreadPool(3); networkIO = Executors.newFixedThreadPool(3); mainThread = new MainThreadExecutor(); }
    public static AppExecutors getInstance() { if (instance == null) synchronized (AppExecutors.class) { if (instance == null) instance = new AppExecutors(); } return instance; }
    public ExecutorService diskIO() { return diskIO; }
    public ExecutorService mediaScanIO() { return mediaScanIO; }
    public ExecutorService networkIO() { return networkIO; }
    public Executor mainThread() { return mainThread; }
    private static final class MainThreadExecutor implements Executor {
        private final Handler h = new Handler(Looper.getMainLooper());
        @Override public void execute(@NonNull Runnable c) { h.post(c); }
    }
}
