package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlockEntity;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayMenu;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherBlockEntity;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherMenu;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarMenu;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.foundation.gui.menu.MenuType;
import net.minecraft.core.Registry;

/** Create Fly's menu types (opened through its MenuProvider); screens are registered in the client registry. */
public class AllMenuTypes {

    public static final MenuType<TrackerBarBlockEntity> TRACKER_BAR_MENU =
            register("tracker_bar", TrackerBarMenu::create);

    public static final MenuType<KeyboardRelayBlockEntity> KEYBOARD_RELAY_MENU =
            register("keyboard_relay", KeyboardRelayMenu::create);

    public static final MenuType<RollPuncherBlockEntity> ROLL_PUNCHER_MENU =
            register("roll_puncher", RollPuncherMenu::create);

    private static <T> MenuType<T> register(String name, MenuType<T> type) {
        return Registry.register(CreateRegistries.MENU_TYPE, PipeOrgans.asResource(name), type);
    }

    public static void register() {
    }
}
