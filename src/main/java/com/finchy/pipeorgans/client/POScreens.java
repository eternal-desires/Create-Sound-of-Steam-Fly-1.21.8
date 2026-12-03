package com.finchy.pipeorgans.client;

import com.finchy.pipeorgans.PipeOrgans;
import com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import org.jetbrains.annotations.Nullable;

/** Reads the block entity a Create Fly menu was opened for (upstream's MenuBase#createOnClient). */
@Environment(EnvType.CLIENT)
public final class POScreens {
    private POScreens() {
    }

    @Nullable
    public static <T extends SmartBlockEntity> T readHolder(Minecraft mc, RegistryFriendlyByteBuf extraData, Class<T> type) {
        Object be = AbstractSimiContainerScreen.getBlockEntity(mc, extraData);
        if (!type.isInstance(be))
            return null;
        T holder = type.cast(be);
        try (ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(holder.problemPath(), PipeOrgans.LOGGER)) {
            holder.readClient(TagValueInput.create(logging, extraData.registryAccess(), extraData.readNbt()));
        }
        return holder;
    }
}
