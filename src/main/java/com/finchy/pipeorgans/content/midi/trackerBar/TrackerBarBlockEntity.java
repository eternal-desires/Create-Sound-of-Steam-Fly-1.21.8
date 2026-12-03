package com.finchy.pipeorgans.content.midi.trackerBar;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.content.midi.MidiSequencerBehaviour;
import com.finchy.pipeorgans.content.midi.MidiSourceBehaviour;
import com.finchy.pipeorgans.init.AllBlockEntities;
import com.finchy.pipeorgans.init.AllDataComponents;
import com.finchy.pipeorgans.init.AllSoundEvents;
import com.finchy.pipeorgans.util.MidiLoadException;
import com.finchy.pipeorgans.util.MidiUtils;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import com.zurrtum.create.foundation.gui.menu.MenuProvider;
import com.finchy.pipeorgans.init.AllItems;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import javax.sound.midi.ShortMessage;
import java.util.List;

@SuppressWarnings({"DataFlowIssue", "NullableProblems"})
public class TrackerBarBlockEntity extends KineticBlockEntity implements MenuProvider {

    private boolean buttonsEnabled = false;

    public TrackerBarInventory inventory;
    protected final ContainerData data;

    public float rollerAngle = 0f;
    public static final float MAX_ROLLER_VELOCITY = 21.666f;
    public static final float SCROLL_SPEED = 1/32f;

    MidiSourceBehaviour midiSourceBehaviour;
    MidiSequencerBehaviour midiSequencerBehaviour;

    public static class TrackerBarInventory extends ItemStackHandler {
        private final TrackerBarBlockEntity be;

        public TrackerBarInventory(TrackerBarBlockEntity be) {
            super(1);
            this.be = be;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            super.setItem(slot, stack);
            onContentsChanged(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack removed = super.removeItem(slot, amount);
            if (!removed.isEmpty() && getItem(slot).isEmpty())
                onContentsChanged(slot);
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack removed = super.removeItemNoUpdate(slot);
            if (!removed.isEmpty())
                onContentsChanged(slot);
            return removed;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return AllItems.MUSIC_ROLL.isIn(stack);
        }

        @Override
        public void setChanged() {
            be.setChanged();
        }

        protected void onContentsChanged(int slot) {
            if (be.level != null && !be.level.isClientSide && be.midiSequencerBehaviour != null) {
                be.onRollChanged();
            }
            be.setChanged();
        }
    }

    public TrackerBarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        inventory = new TrackerBarInventory(this);
        data = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex) {
                    case 0 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(0);
                    case 1 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(1);
                    case 2 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(2);
                    case 3 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(3);
                    case 4 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(4);
                    case 5 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(5);
                    case 6 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(6);
                    case 7 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(7);
                    case 8 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(8);
                    case 9 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(9);
                    case 10 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(10);
                    case 11 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(11);
                    case 12 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(12);
                    case 13 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(13);
                    case 14 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(14);
                    case 15 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.channelInstruments.get(15);

                    case 16 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.isPlaying() ? 1 : 0;
                    case 17 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.getTickPosition();
                    case 18 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.getEndTick();
                    case 19 -> TrackerBarBlockEntity.this.midiSequencerBehaviour.get10xBPM();
                    case 20 -> TrackerBarBlockEntity.this.buttonsEnabled ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int pIndex, int pValue) {
                // nuh uh
            }

            @Override
            public int getCount() {
                return 21;
            }
        };
    }

    /** Item transfer (funnels, hoppers) into the music roll slot: NeoForge's item handler capability. */
    public static void registerCapabilities() {
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> InventoryStorage.of(be.inventory, side),
                AllBlockEntities.TRACKER_BAR_BLOCK_ENTITY.get());
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(midiSourceBehaviour = new MidiSourceBehaviour(this));
        behaviours.add(midiSequencerBehaviour = new MidiSequencerBehaviour(this));
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !level.isClientSide)
            onBlockRemoved();
        Containers.dropContents(level, worldPosition, inventory);
    }

    public void onBlockRemoved() {
        midiSourceBehaviour.link.stopAllNotes();
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        inventory.writeSlots(tag);
        tag.putBoolean("ButtonsEnabled", buttonsEnabled);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        inventory.readSlots(tag);
        buttonsEnabled = tag.getBooleanOr("ButtonsEnabled", buttonsEnabled);
        if (level != null && !clientPacket && midiSequencerBehaviour != null) {
            onRollChanged();
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.pipeorgans.tracker_bar");
    }

    @Override
    public @Nullable TrackerBarMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer, RegistryFriendlyByteBuf extraData) {
        sendToMenu(extraData);
        return TrackerBarMenu.create(pContainerId, pPlayerInventory, this, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (midiSequencerBehaviour.isPlaying() && speed != 0) {
            midiSequencerBehaviour.tickSequencer();
            rollerAngle += MAX_ROLLER_VELOCITY;
        }
    }

    public void setButtonsEnabled(boolean enabled) {
        buttonsEnabled = enabled;
    }

    public float getRollerAngle(float partialTicks) {
        return (midiSequencerBehaviour.isPlaying() && speed != 0) ? (rollerAngle + MAX_ROLLER_VELOCITY*partialTicks)/360 : rollerAngle;
    }

    public float getScrollSpeed() {
        return (midiSequencerBehaviour.isPlaying() && speed != 0) ? SCROLL_SPEED : 0;
    }

    public void onRollChanged() {
        ItemStack stack = inventory.getItem(0);
        midiSequencerBehaviour.unloadSequence();
        if (stack.isEmpty()) {
            buttonsEnabled = false;
            if (!level.isClientSide) level.playSound(null, getBlockPos(), AllSoundEvents.TRACKER_BAR_CHANGE_ROLL.get(), SoundSource.BLOCKS, 1f, 1f);
        } else if (MidiUtils.isMusicRollValid(stack)) {
            if (!level.isClientSide) level.playSound(null, getBlockPos(), AllSoundEvents.TRACKER_BAR_CHANGE_ROLL.get(), SoundSource.BLOCKS, 1f, 1f);
            try {
                midiSequencerBehaviour.loadSequence(stack.get(AllDataComponents.MIDI_FILE), stack.get(AllDataComponents.MIDI_OWNER));
                buttonsEnabled = true;
            } catch (MidiLoadException e) {
                PipeOrgans.LOGGER.warn(e.toString());
                buttonsEnabled = false;
            }
        } else {
            buttonsEnabled = false;
        }
    }

    public boolean getButtonsEnabled() {
        return buttonsEnabled;
    }

    public void pressTogglePlayButton() {
        if (midiSequencerBehaviour.isSequenceLoaded()) {
            midiSequencerBehaviour.toggleSequencer();
        }
    }

    public void pressStopButton() {
        midiSequencerBehaviour.restartPlayback();
    }

    public void handleNote(ShortMessage sm) {
        midiSourceBehaviour.handleNote(sm);
    }

    public void stopAllNotes() {
        midiSourceBehaviour.link.stopAllNotes();
    }

}
