package com.finchy.pipeorgans.content.midi.keyboardRelay;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import com.finchy.pipeorgans.content.midi.MidiSourceBehaviour;
import com.finchy.pipeorgans.init.AllSoundEvents;
import com.finchy.pipeorgans.midi.client.ClientMidiHandler;
import com.finchy.pipeorgans.util.MidiUtils;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import com.zurrtum.create.foundation.gui.menu.MenuProvider;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.ShortMessage;
import java.util.List;
import java.util.UUID;

@SuppressWarnings({"DataFlowIssue", "NullableProblems"})
public class KeyboardRelayBlockEntity extends SmartBlockEntity implements MenuProvider {

    /** Players using a keyboard relay (NeoForge kept this as the player's persistent "IsUsingKBRelay" flag). */
    private static final Set<UUID> USING_PLAYERS = ConcurrentHashMap.newKeySet();

    private UUID user;
    private UUID prevUser;
    private boolean deactivatedThisTick;

    MidiSourceBehaviour midiSourceBehaviour;

    public KeyboardRelayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(midiSourceBehaviour = new MidiSourceBehaviour(this));
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel)
            onBlockRemoved();
    }

    public void onBlockRemoved() {
        if (this.user == null)
            return;
        Entity playerEntity = ((ServerLevel)this.level).getEntity(this.user);
        if (playerEntity instanceof Player player) {
            if (isUsedBy(player)) {
                user = null;
                if (player != null) {
                    USING_PLAYERS.remove(player.getUUID());
                    midiSourceBehaviour.link.stopAllNotes();
                }
            }
        }
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        // (the MIDI source behaviour is written by SmartBlockEntity itself)
        if (user != null)
            tag.store("User", UUIDUtil.CODEC, user);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        user = tag.read("User", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.pipeorgans.keyboard_relay");
    }

    @Override
    public @Nullable KeyboardRelayMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer, RegistryFriendlyByteBuf extraData) {
        sendToMenu(extraData);
        return KeyboardRelayMenu.create(pContainerId, pPlayerInventory, this);
    }

    public void tryStartUsing(Player player) {
        if (!deactivatedThisTick && !hasUser() && !playerIsUsing(player) && playerInRange(player, level, worldPosition)) {
            startUsing(player);
        }
    }

    public void tryStopUsing(Player player) {
        if (isUsedBy(player)) {
            stopUsing(player);
        }
    }

    private void startUsing(Player player) {
        user = player.getUUID();
        USING_PLAYERS.add(player.getUUID());

        level.setBlock(worldPosition, getBlockState().setValue(KeyboardRelayBlock.ACTIVE, true), 3);
        playOpenSound(level, getBlockPos());
        sendData();
    }

    @Environment(EnvType.CLIENT)
    private void tryToggleActive() {
        if (user == null && Minecraft.getInstance().player.getUUID().equals(prevUser)) {
            ClientMidiHandler.deactivateInKBR();
        } else if (prevUser == null && Minecraft.getInstance().player.getUUID().equals(user)) {
            ClientMidiHandler.activateInKBR(worldPosition);
        }
    }

    private void stopUsing(Player player) {
        user = null;
        if (player != null) {
            USING_PLAYERS.remove(player.getUUID());
        }
        level.setBlock(worldPosition, getBlockState().setValue(KeyboardRelayBlock.ACTIVE, false).setValue(KeyboardRelayBlock.TRANSMITTING, false), 3);
        
        deactivatedThisTick = true;
        midiSourceBehaviour.link.stopAllNotes();
        playCloseSound(level, getBlockPos());
        sendData();
    }

    public static boolean playerIsUsing(Player player) {
        return USING_PLAYERS.contains(player.getUUID());
    }

    public boolean isUsedBy(Player player) {
        return hasUser() && user.equals(player.getUUID());
    }

    public boolean hasUser() {
        return user != null;
    }

    @Override
    public void tick() {
        super.tick();
        
        if (level.isClientSide) {
            tryToggleActive(); // client only
            prevUser = user;
        } else {
            deactivatedThisTick = false;
            if (!(level instanceof ServerLevel) || user==null) { // only executing on server level, or if no valid user
                return;
            }

            Entity entity = ((ServerLevel) level).getEntity(user);
            if (!(entity instanceof Player player)) { // if user is somehow not a player
                stopUsing(null);
                return;
            }

            if (!playerInRange(player, level, worldPosition) || !playerIsUsing(player)) { // if user no longer in range... or if they stopped using it without stopping using it?
                stopUsing(player);
            }
        }
    }

    public void handleMidiMessage(MidiMessage mm) {
        if (mm instanceof ShortMessage sm && (MidiUtils.isNoteOn(sm) || MidiUtils.isNoteOff(sm))) {
            midiSourceBehaviour.handleNote(sm);
        }
    }

    public static boolean playerInRange(Player player, Level world, BlockPos pos) {
        if (player.level() != world) {
            return false;
        }
        return player.distanceToSqr(Vec3.atCenterOf(pos)) < Math.pow(player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), 2);
    }

    private void playOpenSound (Level pLevel, BlockPos pPos){
        SoundEvent openSound;
        openSound = AllSoundEvents.KBR_OPEN.get();
        pLevel.playSound(null, pPos, openSound, SoundSource.BLOCKS, 0.5f, 1f);
    }

    private void playCloseSound (Level pLevel, BlockPos pPos){
        SoundEvent openSound;
        openSound = AllSoundEvents.KBR_CLOSE.get();
        pLevel.playSound(null, pPos, openSound, SoundSource.BLOCKS, 0.5f, 1f);
    }

}
