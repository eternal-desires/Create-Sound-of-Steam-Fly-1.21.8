package com.finchy.pipeorgans.content.midi;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.finchy.pipeorgans.init.AllDataComponents;
import com.finchy.pipeorgans.init.AllItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class MusicRollItem extends Item {

    public MusicRollItem(Properties pProperties) {
        super(pProperties);
    }

    public static ItemStack create(String midi, String owner) {
        ItemStack roll = AllItems.MUSIC_ROLL.asStack();

        roll.set(AllDataComponents.MIDI_FILE, midi);
        roll.set(AllDataComponents.MIDI_OWNER, owner);

        return roll;
    }

    @Override
    public void appendHoverText(ItemStack pStack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (pStack.has(AllDataComponents.MIDI_FILE)) {
            pTooltipComponents.accept(Component.literal(
                    ChatFormatting.GOLD + pStack.get(AllDataComponents.MIDI_FILE) // add the filename in gold
            ));
        } else {
            pTooltipComponents.accept(Component.translatable("item.pipeorgans.music_roll.invalid").withStyle(ChatFormatting.RED)); // oops, no file
        }
        super.appendHoverText(pStack, context, tooltipDisplay, pTooltipComponents, pIsAdvanced);
    }
}
