package com.finchy.pipeorgans.infrastructure.pipePitchScrollValue;

import com.finchy.pipeorgans.util.PipePitch;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Client half of upstream's PipePitchScrollValueBehaviour (value box, value settings board); the value itself is in
 * {@link ServerPipePitchScrollValueBehaviour}.
 */
@Environment(EnvType.CLIENT)
public class PipePitchScrollValueBehaviour<B extends SmartBlockEntity> extends ScrollValueBehaviour<B, ServerPipePitchScrollValueBehaviour> {

    public PipePitchScrollValueBehaviour(B be, ValueBoxTransform slot, Component label) {
        super(label, be, slot);
        withFormatter(n -> defaultFormatValue());
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(
                label,
                PipePitch.PitchClass.values().length,
                1,
                PipePitch.OctaveGroup.getAllFullComponents(),
                new ValueSettingsFormatter(this::formatValueSetting)
        );
    }

    protected MutableComponent formatValueSetting(ValueSettings setting) {
        return Component.literal(ServerPipePitchScrollValueBehaviour.fromValueSettings(setting).getName());
    }

    protected String defaultFormatValue() {
        return behaviour == null ? "" : behaviour.getPipePitchValue().getName();
    }
}
