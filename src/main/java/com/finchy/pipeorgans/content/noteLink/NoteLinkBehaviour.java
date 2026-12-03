package com.finchy.pipeorgans.content.noteLink;

import com.zurrtum.create.infrastructure.component.ClipboardType;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import java.util.Optional;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.util.PipePitch;
import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.Create;
import com.zurrtum.create.content.equipment.clipboard.ClipboardCloneable;
import com.zurrtum.create.infrastructure.component.ClipboardContent;
import com.zurrtum.create.content.redstone.link.IRedstoneLinkable;
import com.zurrtum.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class NoteLinkBehaviour extends BlockEntityBehaviour<SmartBlockEntity> implements IRedstoneLinkable, ClipboardCloneable {

    public static final BehaviourType<NoteLinkBehaviour> TYPE = new BehaviourType<>();

    public enum Mode {
        TRANSMIT,
        RECEIVE
    }

    RedstoneLinkNetworkHandler.Frequency keyFrequency;
    PipePitch pitch;


    public boolean newPosition;
    private Mode mode;
    private IntSupplier transmission;
    private IntConsumer updateSignalCallback;

    private Runnable onLoadedCallback = null;

    protected NoteLinkBehaviour(SmartBlockEntity be) {
        super(be);
        keyFrequency = RedstoneLinkNetworkHandler.Frequency.EMPTY;
        pitch = PipePitch.DEFAULT;
        newPosition = true;
    }

    public static NoteLinkBehaviour receiver(SmartBlockEntity be,
                                             IntConsumer updateSignalCallback) {
        NoteLinkBehaviour noteLinkBehaviour = new NoteLinkBehaviour(be);
        noteLinkBehaviour.updateSignalCallback = updateSignalCallback;
        noteLinkBehaviour.mode = Mode.RECEIVE;
        return noteLinkBehaviour;
    }

    public static NoteLinkBehaviour transmitter(SmartBlockEntity be,
                                                IntSupplier transmission) {
        NoteLinkBehaviour noteLinkBehaviour = new NoteLinkBehaviour(be);
        noteLinkBehaviour.transmission = transmission;
        noteLinkBehaviour.mode = Mode.TRANSMIT;
        return noteLinkBehaviour;
    }

    // FIXME: The network setup seems to not work well on world load. Possible solutions:
    // - Defer the link behaviour addition like the redstone link does it
    // - Mixin to the network handler to apply the "one-to-one loading problem" fix implemented there for LinkBehavior
    //   (see https://github.com/Creators-of-Create/Create/blob/mc1.20.1/dev/src/main/java/com/simibubi/create/content/redstone/link/RedstoneLinkNetworkHandler.java#L122)
    // Both done, still seems to have issues. Needs further investigation.

    public NoteLinkBehaviour withOnLoadedCallback(Runnable onLoadedCallback) {
        this.onLoadedCallback = onLoadedCallback;
        return this;
    }

    public void copyDataFrom(NoteLinkBehaviour behaviour) {
        if (behaviour == null)
            return;
        keyFrequency = behaviour.keyFrequency;
        pitch = behaviour.pitch;
    }

    @Override
    public boolean isListening() {
        return mode == Mode.RECEIVE;
    }

    @Override
    public int getTransmittedStrength() {
        return mode == Mode.TRANSMIT ? transmission.getAsInt() : 0;
    }

    @Override
    public void setReceivedStrength(int networkPower) {
        if (!newPosition)
            return;
        updateSignalCallback.accept(networkPower);
    }

    public void notifySignalChange() {
        getHandler().updateNetworkOf(getWorld(), this);
    }

    @Override
    public void initialize() {
        super.initialize();
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour initializing at {}", blockEntity.getBlockPos());
        if (onLoadedCallback == null)
                onLoadedCallback = () -> PipeOrgans.LOGGER.warn("Empty NoteLinkBehaviour onLoadedCallback.");
        if (getWorld().isClientSide)
            return;
        getHandler().addToNetwork(getWorld(), this);
        newPosition = true;
    }

    @Override
    public Couple<RedstoneLinkNetworkHandler.Frequency> getNetworkKey() {
        return Couple.create(keyFrequency, pitch.getMappedFrequency());
    }

    @Override
    public void unload() {
        super.unload();
        if (getWorld().isClientSide)
            return;
        getHandler().removeFromNetwork(getWorld(), this);
    }

    @Override
    public boolean isSafeNBT() {
        return true;
    }

    @Override
    public void write(ValueOutput nbt, boolean clientPacket) {
        super.write(nbt, clientPacket);
        nbt.store("Key", ItemStack.OPTIONAL_CODEC, keyFrequency.getStack());
        nbt.putString("Pitch", pitch.getNormalizedName());
        nbt.putLong("LastKnownPosition", blockEntity.getBlockPos()
                .asLong());
    }

    @Override
    public void read(ValueInput nbt, boolean clientPacket) {
        long positionInTag = blockEntity.getBlockPos()
                .asLong();
        long positionKey = nbt.getLongOr("LastKnownPosition", 0L);
        newPosition = positionInTag != positionKey;

        super.read(nbt, clientPacket);
        keyFrequency = RedstoneLinkNetworkHandler.Frequency.of(nbt.read("Key", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));

        pitch = nbt.getString("Pitch").map(PipePitch::fromNormalizedName).orElse(PipePitch.DEFAULT);

        if (onLoadedCallback == null)
            PipeOrgans.LOGGER.warn("NoteLinkBehaviour read from NBT with null onLoadedCallback");
        else
            onLoadedCallback.run();
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour read from NBT: keyFrequency={}, pitch={}, newPos={}", keyFrequency.getStack(), pitch.getNormalizedName(), newPosition);
    }
    
    public void rightClickKeyFrequency(Player player, ItemStack stack) {
        setKeyFrequency(stack);
        updateHeldClipboard(player);
    }

    public void setKeyFrequency(ItemStack stack) {
        stack = stack.copy();
        stack.setCount(1);
        ItemStack toCompare = getKey();
        boolean changed = !ItemStack.isSameItemSameComponents(stack, toCompare);

        if (changed)
            getHandler().removeFromNetwork(getWorld(), this);

        this.keyFrequency = RedstoneLinkNetworkHandler.Frequency.of(stack);
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour changed key frequency to {}", keyFrequency.getStack());

        if (!changed)
            return;

        blockEntity.sendData();
        getHandler().addToNetwork(getWorld(), this);
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour updated network connection after key frequency change");
    }

    public void setPitch(PipePitch newPitch) {
        boolean changed = !(pitch.getNormalizedName().equals(newPitch.getNormalizedName()));
        if (changed)
            getHandler().removeFromNetwork(getWorld(), this);

        pitch = newPitch;
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour changed pitch to {}", pitch.getNormalizedName());
        
        if (!changed)
            return;
        
        blockEntity.sendData();
        getHandler().addToNetwork(getWorld(), this);
        //PipeOrgans.LOGGER.debug("NoteLinkBehaviour updated network connection after pitch change");
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    private RedstoneLinkNetworkHandler getHandler() {
        return Create.REDSTONE_LINK_NETWORK_HANDLER;
    }
    
    public boolean testHit(Vec3 hit) {
        return NoteLinkSlots.testKeyHit(blockEntity.getBlockState(), blockEntity.getBlockPos(), hit);
    }

    @Override
    public boolean isAlive() {
        Level level = getWorld();
        BlockPos pos = getPos();
        if (blockEntity.isChunkUnloaded())
            return false;
        if (blockEntity.isRemoved())
            return false;
        if (!level.isLoaded(pos))
            return false;
        return level.getBlockEntity(pos) == blockEntity;
    }

    @Override
    public BlockPos getLocation() {
        return getPos();
    }

    @Override
    public String getClipboardKey() {
        return "MusicalFrequency";
    }
    
    //todo: move clipboard behaviour from behaviour into block entity
    //todo: add ability to copy/paste between note links and redstone links

    @Override
    public boolean writeToClipboard(ValueOutput tag, Direction side) {
        tag.store("Key", ItemStack.OPTIONAL_CODEC, keyFrequency.getStack());
        tag.putString("Pitch", pitch.getNormalizedName());
        return true;
    }

    @Override
    public boolean readFromClipboard(ValueInput tag, Player player, Direction side, boolean simulate) {
        Optional<ItemStack> key = tag.read("Key", ItemStack.OPTIONAL_CODEC);
        Optional<String> pitchName = tag.getString("Pitch");
        if (key.isEmpty() || pitchName.isEmpty())
            return false;
        if (simulate)
            return true;

        setKeyFrequency(key.get());
        PipePitch readPitch = PipePitch.fromNormalizedName(pitchName.get());
        setPitch(readPitch);
        
        if (blockEntity instanceof NoteLinkBlockEntity nlbe) {
            nlbe.setPitchSlot(readPitch);
        }
        
        return true;
    }

    public void updateHeldClipboard(Player player) {
        ItemStack mainhand = player.getMainHandItem(); // get item in mainhand
        boolean mainhandIsClipboard = mainhand.is(com.zurrtum.create.AllBlocks.CLIPBOARD.asItem());
        ItemStack offhand = player.getOffhandItem(); // get item in offhand
        boolean offhandIsClipboard = offhand.is(com.zurrtum.create.AllBlocks.CLIPBOARD.asItem());
        if (!mainhandIsClipboard && !offhandIsClipboard) return; // if the player isn't holding any clipboards, return

        ItemStack clipboardStack;
        if (mainhandIsClipboard) // if there's a clipboard in the mainhand, prioritise that
            clipboardStack = mainhand;
        else // otherwise use the clipboard in the offhand
            clipboardStack = offhand;

        ClipboardContent clipboardContent = clipboardStack.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY);

        CompoundTag copiedTag = new CompoundTag(); // make a new tag to put in "CopiedValues"
        CompoundTag musicalFreqTag = new CompoundTag(); // make a new tag to put in "MusicalFrequency"
        musicalFreqTag.putString("Pitch", pitch.getNormalizedName()); // default to F#-1
        musicalFreqTag.put("Key", encodeStack(getWorld().registryAccess(), getKey())); // default to no key item
        musicalFreqTag.putBoolean("Receiver", blockEntity.getBlockState().getValue(NoteLinkBlock.RECEIVER));

        copiedTag.put("MusicalFrequency", musicalFreqTag);
        clipboardStack.set(AllDataComponents.CLIPBOARD_CONTENT, clipboardContent.setType(ClipboardType.WRITTEN).setCopiedValues(copiedTag)); // apply the tags to the clipboard
    }

    /** 1.21.8 has no ItemStack#saveOptional: the same NBT through the optional stack codec. */
    public static Tag encodeStack(HolderLookup.Provider registries, ItemStack stack) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
                .getOrThrow();
    }

    public static ItemStack decodeStack(HolderLookup.Provider registries, Tag tag) {
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
                .result().orElse(ItemStack.EMPTY);
    }

    public void ackNewPos() {
        this.newPosition = false;
    }
    public void forceNewPos() {
        this.newPosition = true;
    }

    public RedstoneLinkNetworkHandler.Frequency getKeyFrequency() {
        return keyFrequency;
    }

    public ItemStack getKey() {
        ItemStack is = keyFrequency.getStack().copy();
        is.setCount(1);
        return is;
    }

    public PipePitch getPitch() {
        return pitch;
    }
}
