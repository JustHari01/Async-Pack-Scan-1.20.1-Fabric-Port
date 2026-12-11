package io.gitlab.jfronny.aps;

import java.util.concurrent.Future;
import java.util.function.Consumer;

public interface AsyncResourcePackManager {
    default Future<Void> scanPacksAsync(Consumer<Future<Void>> callback) {
        throw new IllegalStateException("Async pack scan not injected");
    }
}
