package com.message.sms.mms.chat.common;

import androidx.annotation.NonNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class AppExecutors {
    private static final AtomicInteger THREAD_NUMBER = new AtomicInteger(1);

    private static final ExecutorService BACKGROUND = createPool("app-bg", 1, 2, 128);
    private static final ExecutorService NETWORK = createPool("app-net", 1, 2, 64);
    private static final ExecutorService IMAGES = createPool("app-img", 1, 2, 64);

    private AppExecutors() {
    }

    @NonNull
    private static ExecutorService createPool(@NonNull String namePrefix, int core, int max, int queueCapacity) {
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, namePrefix + "-" + THREAD_NUMBER.getAndIncrement());
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        };
        ThreadPoolExecutor executor = new ThreadPoolExecutor(core, max, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(queueCapacity), factory, new ThreadPoolExecutor.DiscardOldestPolicy());
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }

    public static void executeBackground(@NonNull Runnable runnable) {
        safeExecute(BACKGROUND, runnable);
    }

    public static void executeNetwork(@NonNull Runnable runnable) {
        safeExecute(NETWORK, runnable);
    }

    public static void executeImages(@NonNull Runnable runnable) {
        safeExecute(IMAGES, runnable);
    }

    private static void safeExecute(@NonNull ExecutorService executor, @NonNull Runnable runnable) {
        try {
            executor.execute(runnable);
        } catch (OutOfMemoryError | RejectedExecutionException first) {
            try {
                System.gc();
            } catch (Throwable ignored) {
            }
            try {
                executor.execute(runnable);
            } catch (Throwable ignored) {
            }
        }
    }
}