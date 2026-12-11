package io.gitlab.jfronny.aps.mixin;

import io.gitlab.jfronny.aps.AsyncResourcePackManager;
import io.gitlab.jfronny.aps.impl.VoidFuture;
import net.minecraft.resource.ResourcePackManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;

@Mixin(ResourcePackManager.class)
public abstract class ResourcePackManagerMixin implements AsyncResourcePackManager {
    private static final ForkJoinPool APS$POOL = ForkJoinPool.commonPool();
    @Shadow
    public abstract void scanPacks();

    @Override
    public Future<Void> scanPacksAsync(Consumer<Future<Void>> callback) {
        class ScanTask extends FutureTask<Void> {
            ScanTask() {
                super(() -> null);
            }

            @Override
            public void run() {
                if (isCancelled()) return;
                try {
                    scanPacks();
                    if (!isCancelled()) callback.accept(this);
                    set(null);
                } catch (Throwable failure) {
                    setException(failure);
                }
            }
        }

        ScanTask task = new ScanTask();
        APS$POOL.execute(task);
        return task;
    }
}
