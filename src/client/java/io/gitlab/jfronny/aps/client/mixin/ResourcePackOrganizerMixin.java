package io.gitlab.jfronny.aps.client.mixin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import io.gitlab.jfronny.aps.impl.AsyncPackScan;
import io.gitlab.jfronny.aps.client.impl.ResourcePackOrganizerLockState;
import net.minecraft.client.gui.screen.pack.ResourcePackOrganizer;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import org.spongepowered.asm.mixin.*;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Stream;

@Mixin(ResourcePackOrganizer.class)
public abstract class ResourcePackOrganizerMixin {
    @Shadow @Final private ResourcePackManager resourcePackManager;
    @Shadow @Final List<ResourcePackProfile> enabledPacks;
    @Shadow @Final List<ResourcePackProfile> disabledPacks;

    @Unique private Future<Void> aps$packScan = null;
    @Unique private final ResourcePackOrganizerLockState aps$lock = new ResourcePackOrganizerLockState();

    /**
     * @author JFronny
     * @reason Make reloading asynchronous
     */
    @Overwrite
    public void refresh() {
        if (aps$lock.requestScan().shouldStart()) aps$startScan();
    }

    private void aps$startScan() {
        aps$packScan = resourcePackManager.scanPacksAsync(this::aps$afterScan);
    }

    private void aps$afterScan(Future<Void> task) {
        try (var lock = aps$lock.lockResources()) {
            if (task.isCancelled()) return;
            enabledPacks.retainAll(resourcePackManager.getProfiles());
            disabledPacks.clear();
            disabledPacks.addAll(resourcePackManager.getProfiles());
            disabledPacks.removeAll(enabledPacks);
            if (aps$packScan == task) aps$packScan = null;
        }
        if (aps$lock.emitScanFinished().shouldContinue()) aps$startScan();
    }

    /**
     * @author JFronny
     * @reason Inject lock and resynchronize from pack scan
     */
    @Overwrite
    public void refreshEnabledProfiles() {
        try {
            if (aps$packScan != null) {
                aps$packScan.get();
            }
            try (var lock = aps$lock.lockResources()) {
                // Vanilla statement, copied into here
                this.resourcePackManager.setEnabledProfiles(
                        Lists.reverse(this.enabledPacks)
                                .stream()
                                .map(ResourcePackProfile::getName)
                                .collect(ImmutableList.toImmutableList())
                );
            }
        } catch (InterruptedException | ExecutionException e) {
            AsyncPackScan.LOG.log(System.Logger.Level.ERROR, "Pack scan was interrupted", e);
        }
    }

    /**
     * @author JFronny
     * @reason Inject lock
     */
    @Overwrite
    public Stream<ResourcePackOrganizer.Pack> getDisabledPacks() {
        try (var lock = aps$lock.lockResources()) {
            return this.disabledPacks
                    .stream()
                    .<ResourcePackOrganizer.Pack>map(pack -> ((ResourcePackOrganizer) (Object) this).new DisabledPack(pack))
                    .toList()
                    .stream();
        }
    }

    /**
     * @author JFronny
     * @reason Inject lock
     */
    @Overwrite
    public Stream<ResourcePackOrganizer.Pack> getEnabledPacks() {
        try (var lock = aps$lock.lockResources()) {
            return this.enabledPacks
                    .stream()
                    .<ResourcePackOrganizer.Pack>map(pack -> ((ResourcePackOrganizer) (Object) this).new EnabledPack(pack))
                    .toList()
                    .stream();
        }
    }
}
