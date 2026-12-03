package com.finchy.pipeorgans.content.midi;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlock;
import com.finchy.pipeorgans.util.MidiUtils;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import javax.sound.midi.ShortMessage;

public class MidiSourceBehaviour extends BlockEntityBehaviour<SmartBlockEntity> {

    public static final BehaviourType<MidiSourceBehaviour> TYPE = new BehaviourType<>();

    public ItemStackHandler storedGhostInv;
    public RedstoneMidiTransmitter link;

    protected Level level;
    protected BlockPos pos;

    public MidiSourceBehaviour(SmartBlockEntity be) {
        super(be);
        level = be.getLevel();
        pos = be.getBlockPos();

        storedGhostInv = createGhostInventory(be);

        link = new RedstoneMidiTransmitter(be);
        link.setFrequencyKeysOnLoad(storedGhostInv);
    }

    /** Create Fly's ItemStackHandler is a Container: NeoForge's onContentsChanged(slot) becomes setItem. */
    protected ItemStackHandler createGhostInventory(SmartBlockEntity be) {
        return new ItemStackHandler(16) {
            @Override
            public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
                return true; // change this later
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public void setItem(int slot, ItemStack stack) {
                super.setItem(slot, stack);
                onGhostSlotChanged(slot);
            }
        };
    }

    protected void onGhostSlotChanged(int slot) {
        blockEntity.setChanged();
        if (blockEntity.getLevel() != null && !blockEntity.getLevel().isClientSide()) {
            link.changeFrequencyKey(slot, storedGhostInv.getItem(slot));
        }
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public void write(ValueOutput tag, boolean clientPacket) {
        storedGhostInv.writeSlots(tag.child("frequencyItems"));
    }

    @Override
    public void read(ValueInput tag, boolean clientPacket) {
        storedGhostInv.readSlots(tag.childOrEmpty("frequencyItems"));
        link.setFrequencyKeysOnLoad(storedGhostInv);
    }

    @Override
    public void unload() { // when behaviour unloaded (e.g. BE went out of render distance), stop all notes
        super.unload();
        if (getWorld().isClientSide)
            return;
        link.stopAllNotes();
    }

    public void handleNote(ShortMessage sm) {
        if (MidiUtils.isNoteOn(sm)) { // if note on
            if (!link.areNotesActive()) { // if no notes are currently pressed
                reactToNote(true);
            }
            link.activateNote(sm.getChannel(), sm.getData1(), sm.getData2());

        } else { // if note off
            link.deactivateNote(sm.getChannel(), sm.getData1());
            if (!link.areNotesActive()) { // if the last note has just been taken off
                reactToNote(false);
            }
        }
    }

    public void reactToNote(boolean on) {
        BlockState state = blockEntity.getBlockState();
        state = state.setValue(KeyboardRelayBlock.TRANSMITTING, on);
        blockEntity.getLevel().setBlock(pos, state, 3); //  turn power on/off
    }
}
