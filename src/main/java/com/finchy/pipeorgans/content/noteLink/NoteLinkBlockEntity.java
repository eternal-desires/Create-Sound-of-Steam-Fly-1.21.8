package com.finchy.pipeorgans.content.noteLink;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.infrastructure.pipePitchScrollValue.ServerPipePitchScrollValueBehaviour;
import com.finchy.pipeorgans.init.AllBlocks;
import com.finchy.pipeorgans.util.PipePitch;
import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.infrastructure.component.ClipboardContent;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class NoteLinkBlockEntity extends SmartBlockEntity {

    // The key and pitch slot transforms are client-only now: client.noteLink.NoteLinkSlotTransforms (geometry in NoteLinkSlots)

    private boolean receivedSignalChanged;
    private int receivedSignal;
    private int transmittedSignal;
    private boolean transmitter;

    private NoteLinkBehaviour link;
    private ServerPipePitchScrollValueBehaviour pitchSlot;

    public NoteLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        // the value box with its label is the client behaviour PipePitchScrollValueBehaviour
        pitchSlot = new ServerPipePitchScrollValueBehaviour(this)
                .withPipePitchCallback(this::setPitch); // when value is changed, update the pitch in the block entity
        behaviours.add(pitchSlot);

        transmitter = isTransmitterBlock();
        createNoteLink();
        behaviours.add(link);
    }

    protected void createNoteLink() {
        link = (transmitter ? NoteLinkBehaviour.transmitter(this, this::getTransmittedSignal)
                : NoteLinkBehaviour.receiver(this, this::setReceivedSignal))
                .withOnLoadedCallback(() -> setPitchSlot(link.getPitch())); // when note link behaviour is loaded, update the pitch slot to match
    }

    public int getTransmittedSignal() {
        return transmittedSignal;
    }

    public void setReceivedSignal(int power) {
        if (receivedSignal != power)
            receivedSignalChanged = true;
        receivedSignal = power;
    }

    public void transmit(int strength) {
        transmittedSignal = strength;
        if (link != null)
            link.notifySignalChange();
    }

    @Override
    protected void write(ValueOutput compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        compound.putBoolean("Transmitter", transmitter);
        compound.putInt("Receive", receivedSignal);
        compound.putBoolean("ReceivedChanged", receivedSignalChanged);
        compound.putInt("Transmit", transmittedSignal);
        //PipeOrgans.LOGGER.debug("Stored NoteLink ({}): '{}'", getBlockPos(), compound.getAsString());
    }

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
        super.read(compound, clientPacket);
		transmitter = compound.getBooleanOr("Transmitter", false);

		receivedSignal = compound.getIntOr("Receive", 0);
		receivedSignalChanged = compound.getBooleanOr("ReceivedChanged", false);
		if (level == null || level.isClientSide || !link.newPosition)
			transmittedSignal = compound.getIntOr("Transmit", 0);

        //PipeOrgans.LOGGER.debug("Loaded NoteLink ({}): '{}'", getBlockPos(), compound.getAsString());
	}

    @Nullable
    public ItemStack getKey() {
        if (link != null)
            return link.getKey();
        return ItemStack.EMPTY;
    }

    public void setKey(ItemStack key) {
        //PipeOrgans.LOGGER.debug("NoteLinkBlockEntity.setKey: key set to {}", key);
        if (link != null)
            link.setKeyFrequency(key);
    }

    @Nullable
    public PipePitch getPitch() {
        if (link != null) {
            return link.getPitch();
        }
        return PipePitch.DEFAULT;
    }

    public void setPitch(PipePitch pitch) {
        //PipeOrgans.LOGGER.debug("NoteLinkBlockEntity.setPitch: pitch set to {}", pitch);
        if (link != null)
            link.setPitch(pitch);
    }
    
    public void setPitchSlot(PipePitch pitch) {
        pitchSlot.setValueSilent(pitch);
    }

    @Override
    public void tick() {
        super.tick();

        if (isTransmitterBlock() != transmitter) {
            transmitter = isTransmitterBlock();
            NoteLinkBehaviour prev = link;
            removeBehaviour(NoteLinkBehaviour.TYPE);
            createNoteLink();
            link.copyDataFrom(prev);
            attachBehaviourLate(link);
        }

        if (transmitter)
            return;
        if (level == null || level.isClientSide)
            return;

        BlockState blockState = getBlockState();
        if (!AllBlocks.NOTE_LINK.has(blockState))
            return;

        if ((receivedSignal > 0) != blockState.getValue(NoteLinkBlock.POWERED)) {
            receivedSignalChanged = true;
            level.setBlockAndUpdate(worldPosition, blockState.cycle(NoteLinkBlock.POWERED));
        }

        if (receivedSignalChanged) {
            updateSelfAndAttached(blockState);
        }
    }

    // Block destroyed or picked up by a contraption. Usually detaches kinetics
    @Override
    public void remove() {
        super.remove();

        //PipeOrgans.LOGGER.debug("NoteLinkBlockEntity.remove called at {}", worldPosition);

        updateSelfAndAttached(getBlockState());
    }

    public void updateSelfAndAttached(BlockState blockState) {
        if (level == null)
            return; // safety check, also so IDEA stops complaining
        Direction attachedFace = blockState.getValue(NoteLinkBlock.FACING)
                .getOpposite();
        BlockPos attachedPos = worldPosition.relative(attachedFace);
        level.updateNeighborsAt(worldPosition, level.getBlockState(worldPosition)
                .getBlock());
        level.updateNeighborsAt(attachedPos, level.getBlockState(attachedPos)
                .getBlock());
        receivedSignalChanged = false;
    }

    protected Boolean isTransmitterBlock() {
        return !getBlockState().getValue(NoteLinkBlock.RECEIVER);
    }

    public int getReceivedSignal() {
        return receivedSignal;
    }
    
    public void handleHeldClipboard(Player player, ItemStack offhand) {
        if (!offhand.is(com.zurrtum.create.AllBlocks.CLIPBOARD.asItem())) return; // return if player isn't holding a clipboard in offhand

        ClipboardContent clipboardContent = offhand.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY);
        CompoundTag copiedValues = clipboardContent.copiedValues().orElse(new CompoundTag());

        CAPDirection direction = !player.isShiftKeyDown() ? CAPDirection.FORWARD : CAPDirection.BACKWARD;

        if (copiedValues.contains("MusicalFrequency")) { // if the clipboard has been used to place note links before
            
            CompoundTag musicalFreqTag = copiedValues.getCompoundOrEmpty("MusicalFrequency"); // get the NBT data relating to note links
            PipePitch pitch = PipePitch.fromNormalizedName(musicalFreqTag.getStringOr("Pitch", ""));
            PipePitch next = direction.map(pitch.next(), pitch.prev()); // get the pitch above/below what's written on the clipboard

            boolean shouldBeReceiver = musicalFreqTag.getBooleanOr("Receiver", false);
            
            applyClipboardSettings(next, NoteLinkBehaviour.decodeStack(level.registryAccess(), musicalFreqTag.getCompoundOrEmpty("Key")), shouldBeReceiver);
        }
        
        updateHeldClipboard(player);
    }

    public void applyClipboardSettings(PipePitch pitch, ItemStack key, boolean shouldBeReceiver) {
        setPitch(pitch); // set the new pitch
        setPitchSlot(pitch); // set the new pitch on the scroll box
        setKey(Objects.requireNonNull(key)); // set the new key

        NoteLinkBehaviour prev = link;
        removeBehaviour(NoteLinkBehaviour.TYPE);
        createNoteLink();
        link.copyDataFrom(prev);
        attachBehaviourLate(link);
        notifyUpdate();

        updateSelfAndAttached(getBlockState());
        //PipeOrgans.LOGGER.debug("NoteLinkBlockEntity.applyClipboardSettings: about to apply mode change: copyMode={}, shouldBeReceiver={}, currentMode={}", copyMode, shouldBeReceiver, transmitter ? "TRANSMITTER" : "RECEIVER");
        if (shouldBeReceiver == transmitter) {
            //PipeOrgans.LOGGER.debug("NoteLinkBlockEntity.applyClipboardSettings: changing mode to {}", shouldBeReceiver ? "RECEIVER" : "TRANSMITTER");
            BlockState currentState = getBlockState();
            level.setBlockAndUpdate(worldPosition, currentState.setValue(NoteLinkBlock.RECEIVER, shouldBeReceiver));
        }

        level.scheduleTick(getBlockPos(), getBlockState().getBlock(), 1);
    }

    public void updateHeldClipboard(Player player){
        if (link != null)
            link.updateHeldClipboard(player);
    }

    public void reset() {
        transmittedSignal = 0;
        receivedSignal = 0;
        receivedSignalChanged = false;
        link.setKeyFrequency(ItemStack.EMPTY);
        link.setPitch(PipePitch.DEFAULT);
    }
}
