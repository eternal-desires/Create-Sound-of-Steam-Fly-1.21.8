package com.finchy.pipeorgans.content.midi.rollPuncher;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.utility.IInteractionChecker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import com.zurrtum.create.foundation.gui.menu.MenuProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RollPuncherBlockEntity extends SmartBlockEntity implements MenuProvider, IInteractionChecker {

    public RollPuncherInventory inventory;
    public boolean isUploading;
    public String uploadingMidi;
    public float uploadingProgress;
    public boolean sendUpdate;

    public class RollPuncherInventory extends ItemStackHandler {
        public RollPuncherInventory() {
            super(2);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            super.setItem(slot, stack);
            RollPuncherBlockEntity.this.setChanged();
        }

        @Override
        public void setChanged() {
            RollPuncherBlockEntity.this.setChanged();
        }
    }

    public RollPuncherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = new RollPuncherInventory();
        uploadingMidi = null;
        uploadingProgress = 0;
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        inventory.readSlots(tag);
        super.read(tag, clientPacket);

        if (!clientPacket) return;
        if (tag.getBooleanOr("Uploading", false)) {
            isUploading = true;
            uploadingMidi = tag.getStringOr("Midi", "");
            uploadingProgress = tag.getFloatOr("Progress", 0f);
        } else {
            isUploading = false;
            uploadingMidi = null;
            uploadingProgress = 0;
        }
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        inventory.writeSlots(tag);
        super.write(tag, clientPacket);

        if (clientPacket && isUploading) {
            tag.putBoolean("Uploading", true);
            tag.putString("Midi", uploadingMidi);
            tag.putFloat("Progress", uploadingProgress);
        }
    }

    @Override
    public void tick() {
        if (sendUpdate) {
            sendUpdate = false;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 6);
        }
    }

    public void startUpload(String midi) {
        isUploading = true;
        uploadingProgress = 0;
        uploadingMidi = midi;
        sendUpdate = true;
        inventory.setItem(0, ItemStack.EMPTY);
    }

    public void finishUpload() {
        isUploading = false;
        uploadingProgress = 0;
        uploadingMidi = null;
        sendUpdate = true;
    }

    @Override
    public @Nullable RollPuncherMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer, RegistryFriendlyByteBuf extraData) {
        sendToMenu(extraData);
        return RollPuncherMenu.create(pContainerId, pPlayerInventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.pipeorgans.roll_puncher.title");
    }

    @Override
    public void destroy() {
        super.destroy();
        net.minecraft.world.Containers.dropContents(level, worldPosition, inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {}

}
