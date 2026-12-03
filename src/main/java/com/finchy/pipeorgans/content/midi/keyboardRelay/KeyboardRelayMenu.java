package com.finchy.pipeorgans.content.midi.keyboardRelay;

import com.finchy.pipeorgans.init.AllMenuTypes;
import com.zurrtum.create.foundation.gui.menu.GhostItemMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import net.minecraft.world.inventory.Slot;

public class KeyboardRelayMenu extends GhostItemMenu<KeyboardRelayBlockEntity> {

    public KeyboardRelayMenu(int id, Inventory inv, KeyboardRelayBlockEntity be) {
        super(AllMenuTypes.KEYBOARD_RELAY_MENU, id, inv, be);
    }

    @Override
    protected ItemStackHandler createGhostInventory() {
        return contentHolder.midiSourceBehaviour.storedGhostInv;
    }

    @Override
    protected boolean allowRepeats() {
        return true;
    }

    public static KeyboardRelayMenu create(int id, Inventory inv, KeyboardRelayBlockEntity be) {
        return new KeyboardRelayMenu(id, inv, be);
    }

    @Override
    protected void saveData(KeyboardRelayBlockEntity contentHolder) {
        contentHolder.midiSourceBehaviour.storedGhostInv = ghostInventory;
    }

    @Override
    protected void addSlots() {
        addPlayerSlots(12, 161);
        int x = 31;
        int y = 24;
        int slot = 0;

        for (int column=0; column<4; column++) {
            for (int row=0; row<4; row++) {
                addSlot(new Slot(ghostInventory, slot++, column*42 + x, row*20 + y));
            }
        }
    }

}
