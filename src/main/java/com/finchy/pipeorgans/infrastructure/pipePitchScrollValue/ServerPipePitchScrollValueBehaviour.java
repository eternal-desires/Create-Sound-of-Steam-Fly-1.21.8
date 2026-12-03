package com.finchy.pipeorgans.infrastructure.pipePitchScrollValue;

import com.finchy.pipeorgans.content.noteLink.NoteLinkBlockEntity;
import com.finchy.pipeorgans.util.PipePitch;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * The value half of upstream's PipePitchScrollValueBehaviour: Create Fly keeps scroll values in a server behaviour
 * and draws/edits them with a client one ({@link PipePitchScrollValueBehaviour}).
 */
public class ServerPipePitchScrollValueBehaviour extends ServerScrollValueBehaviour {
    // TODO (upstream): Adjust to F#-1 to F#8 range, and use octave groups in the value settings board

    protected int silentUpdates = 0;

    public ServerPipePitchScrollValueBehaviour(SmartBlockEntity be) {
        super(be);
        between(0, PipePitch.HIGHEST.getPitchIndex());
        value = PipePitch.DEFAULT.getPitchIndex();
    }

    @Override
    public boolean writeToClipboard(ValueOutput view, Direction side) {
        return false;
    }

    @Override
    public boolean readFromClipboard(ValueInput view, Player player, Direction side, boolean simulate) {
        return false;
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlDown) {
        PipePitch pitch = fromValueSettings(valueSetting);
        setValue(pitch.getPitchIndex());
        if (blockEntity instanceof NoteLinkBlockEntity nlbe)
            nlbe.updateHeldClipboard(player);
        playFeedbackSound(this);
    }

    @Override
    public ValueSettings getValueSettings() {
        PipePitch pitch = getPipePitchValue();
        return new ValueSettings(
                Optional.ofNullable(pitch.getOctaveGroup()).map(PipePitch.OctaveGroup::ordinal).orElse(0),
                pitch.pitchClass().getIndexOffset()
        );
    }

    public PipePitch getPipePitchValue() {
        return PipePitch.fromPitchIndex(getValue());
    }

    public static PipePitch fromValueSettings(ValueSettings setting) {
        int octaveGroupIndex = setting.row();
        int wrappingOffset = setting.value();
        return PipePitch.fromOctaveGroupAndOffset(octaveGroupIndex + wrappingOffset / PipePitch.PitchClass.values().length, wrappingOffset % PipePitch.PitchClass.values().length);
    }

    public ServerPipePitchScrollValueBehaviour withPipePitchCallback(Consumer<PipePitch> callback) {
        withCallback(n -> callback.accept(PipePitch.fromPitchIndex(n)));
        return this;
    }

    @Override
    public ServerScrollValueBehaviour withCallback(Consumer<Integer> valueCallback) {
        return super.withCallback(v -> {
            if (silentUpdates > 0) {
                silentUpdates--;
                return;
            }
            valueCallback.accept(v);
        });
    }

    public void setValue(PipePitch pitch) {
        setValue(pitch.getPitchIndex());
    }

    public void setValueSilent(PipePitch pitch) {
        // ServerScrollValueBehaviour#setValue only calls back when the value changes
        if (pitch.getPitchIndex() == getValue())
            return;
        silentUpdates++;
        setValue(pitch.getPitchIndex());
    }
}
