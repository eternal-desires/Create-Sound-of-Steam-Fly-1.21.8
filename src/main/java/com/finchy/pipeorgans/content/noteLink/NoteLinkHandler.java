package com.finchy.pipeorgans.content.noteLink;

import com.zurrtum.create.AllItems;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import com.zurrtum.create.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Right-clicking a note link's key slot sets its key item. Fabric's UseBlockCallback runs on both sides: the client
 * answers SUCCESS (so the use is sent to the server and nothing else happens), the server applies the item.
 */
public class NoteLinkHandler {
    public static void register() {
        UseBlockCallback.EVENT.register(NoteLinkHandler::onBlockActivated);
    }

    public static InteractionResult onBlockActivated(Player player, Level level, InteractionHand hand, BlockHitResult ray) {
        BlockPos pos = ray.getBlockPos();
        ItemStack held = player.getItemInHand(hand);

        if (player.isShiftKeyDown() || player.isSpectator())
            return InteractionResult.PASS;

        NoteLinkBehaviour behaviour = BlockEntityBehaviour.get(level, pos, NoteLinkBehaviour.TYPE);
        if (behaviour == null)
            return InteractionResult.PASS;

        if (held.is(AllItems.WRENCH))
            return InteractionResult.PASS;

        if (behaviour.testHit(ray.getLocation())) {
            if (!level.isClientSide)
                behaviour.rightClickKeyFrequency(player, held);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .25f, .1f);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
