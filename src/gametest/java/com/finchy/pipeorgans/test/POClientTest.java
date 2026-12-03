package com.finchy.pipeorgans.test;

import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlockEntity;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayScreen;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherBlockEntity;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherScreen;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarScreen;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlockEntity;
import com.finchy.pipeorgans.init.AllBlocks;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestClientWorldContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Looks at the showcase in singleplayer and on a dedicated server: screenshots of every pipe, the machines, the three
 * menus, the MIDI settings screen and ponder scenes. It fails when the client does not see what the server set up
 * (pitch, goggles), when powered pipes on an active windchest do not start their sound and animation, or when the
 * goggle tooltip is missing. With {@code -Dpipeorgans.clienttest.connect=host:port} the client visits a production
 * server running {@link POProdServer} in serve mode instead.
 */
public class POClientTest implements FabricClientGameTest {
    private static final BlockPos O = POShowcase.ORIGIN;

    private interface Driver {
        void command(String command);

        void build(ClientGameTestContext context);

        void openMenu(BlockPos pos);

        void waitForChunks();
    }

    private record InProcess(TestServerContext server, TestClientWorldContext world) implements Driver {
        @Override
        public void command(String command) {
            server.runCommand(command);
        }

        @Override
        public void build(ClientGameTestContext context) {
            server.runOnServer(s -> {
                ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
                player.setGameMode(GameType.CREATIVE);
                s.overworld().setDayTime(6000);
                s.overworld().setWeatherParameters(100000, 0, false, false);
                s.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, s);
                s.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, s);
            });
            command(String.format(Locale.ROOT, "tp @p %d %d %d", O.getX() + 5, O.getY() + 4, O.getZ() + 3));
            context.waitTicks(20);
            server.runOnServer(s -> {
                try {
                    POShowcase.build(s.overworld(), O);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            context.waitTicks(80);
        }

        @Override
        public void openMenu(BlockPos pos) {
            server.runOnServer(s -> {
                ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
                BlockEntity be = s.overworld().getBlockEntity(pos);
                if (be instanceof com.zurrtum.create.foundation.gui.menu.MenuProvider provider)
                    provider.openHandledScreen(player);
                else
                    throw new AssertionError("No menu block entity at " + pos + ": " + be);
            });
        }

        @Override
        public void waitForChunks() {
            world.waitForChunksRender(600);
        }
    }

    private record Remote(ClientGameTestContext context) implements Driver {
        @Override
        public void command(String command) {
            context.runOnClient(mc -> mc.player.connection.sendCommand(command));
        }

        @Override
        public void build(ClientGameTestContext context) {
            command("time set 6000");
            command("gamerule doDaylightCycle false");
            command("weather clear");
            command(String.format(Locale.ROOT, "tp @p %d %d %d", O.getX() + 5, O.getY() + 4, O.getZ() + 3));
            context.waitTicks(100);
        }

        @Override
        public void openMenu(BlockPos pos) {
            // a real right click, as a player on a server would open it; the keyboard relay's menu needs sneaking,
            // which 1.21.8 sends to the server as player input, so the sneak key is really held
            boolean sneak = pos.equals(keyboardRelay());
            if (sneak) {
                context.getInput().holdKey(options -> options.keyShift);
                context.waitTicks(5);
            }
            context.runOnClient(mc -> {
                net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                        net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), net.minecraft.core.Direction.UP, pos, false);
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            });
            if (sneak) {
                context.waitTicks(5);
                context.getInput().releaseKey(options -> options.keyShift);
            }
        }

        @Override
        public void waitForChunks() {
            context.waitTicks(30);
        }
    }

    static BlockPos trackerBar() {
        return O.offset(2, 0, 11);
    }

    static BlockPos keyboardRelay() {
        return O.offset(4, 0, 11);
    }

    static BlockPos rollPuncher() {
        return O.offset(6, 0, 11);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1600, 900);
        context.runOnClient(mc -> MixinEnvironment.getCurrentEnvironment().audit());

        String remote = System.getProperty("pipeorgans.clienttest.connect");
        if (remote != null) {
            context.runOnClient(mc -> ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(remote),
                    new ServerData("pipeorgans", remote, ServerData.Type.OTHER), false, null));
            context.waitFor(mc -> mc.level != null && mc.player != null && mc.screen == null, 20 * 120);
            Driver driver = new Remote(context);
            look(context, driver, "prod_mp");
            context.runOnClient(mc -> {
                mc.level.disconnect(Component.literal("done"));
                mc.disconnect(new TitleScreen(), false);
            });
            context.waitTicks(40);
            return;
        }

        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            Driver driver = new InProcess(singleplayer.getServer(), singleplayer.getClientWorld());
            look(context, driver, "sp");
            lookAtItems(context, driver, "sp");
            lookAtPonder(context);
        }

        if (!Boolean.getBoolean("pipeorgans.clienttest.skipServer")) {
            try (TestDedicatedServerContext server = context.worldBuilder().createServer()) {
                try (TestServerConnection connection = server.connect()) {
                    look(context, new InProcess(server, connection.getClientWorld()), "mp");
                }
            }
        }
    }

    private void look(ClientGameTestContext context, Driver driver, String prefix) {
        driver.build(context);
        verifyClient(context, prefix);
        driver.command("gamemode spectator @p");
        context.runOnClient(mc -> mc.options.hideGui = true);
        shot(context, driver, prefix + "_overview", O.getX() + 5.5, O.getY() + 9, O.getZ() + 19, 180, 35);
        shot(context, driver, prefix + "_pipes_row1", O.getX() + 5.5, O.getY() + 3, O.getZ() + 4.2, 180, 15);
        shot(context, driver, prefix + "_pipes_row2", O.getX() + 5.5, O.getY() + 3, O.getZ() + 10.2, 180, 15);
        shot(context, driver, prefix + "_pipes_close", O.getX() + 1.5, O.getY() + 2.2, O.getZ() + 2.2, 180, 10);
        shot(context, driver, prefix + "_machines", O.getX() + 6, O.getY() + 2.5, O.getZ() + 15, 180, 25);
        shot(context, driver, prefix + "_tracker_bar", O.getX() + 2.5, O.getY() + 1.4, O.getZ() + 13.8, 180, 30);
        shot(context, driver, prefix + "_note_links", O.getX() + 10.9, O.getY() + 2.4, O.getZ() + 12.6, 180, 50);
        context.runOnClient(mc -> mc.options.hideGui = false);

        driver.command("gamemode creative @p");
        driver.command(String.format(Locale.ROOT, "tp @p %.1f %d %.1f 180 30", O.getX() + 4.5, O.getY() + 1, O.getZ() + 13.5));
        context.waitTicks(20);
        driver.openMenu(trackerBar());
        context.waitFor(mc -> mc.screen instanceof TrackerBarScreen, 100);
        context.waitTicks(10);
        context.takeScreenshot(prefix + "_menu_tracker_bar");
        context.setScreen(() -> null);
        driver.openMenu(keyboardRelay());
        context.waitFor(mc -> mc.screen instanceof KeyboardRelayScreen, 100);
        context.waitTicks(10);
        context.takeScreenshot(prefix + "_menu_keyboard_relay");
        context.setScreen(() -> null);
        driver.openMenu(rollPuncher());
        context.waitFor(mc -> mc.screen instanceof RollPuncherScreen, 100);
        context.waitTicks(10);
        context.takeScreenshot(prefix + "_menu_roll_puncher");
        context.setScreen(() -> null);
        context.runOnClient(mc -> com.finchy.pipeorgans.gui.ClientsideGUIWrapper.openMidiConfigGUI(mc.level));
        context.waitTicks(10);
        context.takeScreenshot(prefix + "_midi_config");
        context.setScreen(() -> null);
    }

    /** The client side of the showcase: synced block entity data, pipe sound and animation, goggle tooltips. */
    private void verifyClient(ClientGameTestContext context, String prefix) {
        context.waitFor(mc -> {
            List<String> problems = clientProblems(mc);
            if (!problems.isEmpty())
                System.out.println("[pipeorgans-clienttest] waiting: " + problems);
            return problems.isEmpty();
        }, 20 * 30);
        context.runOnClient(mc -> System.out.println("[pipeorgans-clienttest] " + prefix + " client checks passed; sound engine "
                + "playing pipe sounds: " + playingPipeSounds(mc)));
    }

    private static List<String> clientProblems(Minecraft mc) {
        List<String> problems = new ArrayList<>();
        int sounding = 0, animated = 0, pipes = 0;
        for (int row = 0; row < 2; row++)
            for (int x = 0; x < 12; x++) {
                BlockPos pos = O.offset(x, 1, row * 6);
                if (!(mc.level.getBlockEntity(pos) instanceof GenericPipeBlockEntity be))
                    continue;
                pipes++;
                if (x % 4 == 0 && !be.hasGoggles())
                    problems.add("no goggles at " + pos);
                boolean vertical = !((com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlock) be.getBlockState().getBlock()).isHorizontal();
                if (vertical && be.pitch != 1 + x % 3)
                    problems.add(be.getBlockState().getBlock() + " pitch " + be.pitch);
                if (soundInstance(be) != null)
                    sounding++;
                if (be.animation.getValue() > 0.1f)
                    animated++;
                List<Component> tooltip = new ArrayList<>();
                if (!be.addToGoggleTooltip(tooltip, false) || tooltip.isEmpty())
                    problems.add("no goggle tooltip at " + pos);
            }
        if (pipes != 21)
            problems.add("client sees " + pipes + " pipes");
        if (sounding != pipes)
            problems.add(sounding + " of " + pipes + " pipes started a sound");
        if (animated != pipes)
            problems.add(animated + " of " + pipes + " pipes animate");
        if (!(mc.level.getBlockEntity(trackerBar()) instanceof TrackerBarBlockEntity bar) || !bar.getButtonsEnabled())
            problems.add("tracker bar has no roll on the client");
        if (!(mc.level.getBlockEntity(keyboardRelay()) instanceof KeyboardRelayBlockEntity))
            problems.add("no keyboard relay");
        if (!(mc.level.getBlockEntity(rollPuncher()) instanceof RollPuncherBlockEntity))
            problems.add("no roll puncher");
        return problems;
    }

    private static Object soundInstance(GenericPipeBlockEntity be) {
        try {
            Field f = GenericPipeBlockEntity.class.getDeclaredField("soundInstance");
            f.setAccessible(true);
            return f.get(be);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static int playingPipeSounds(Minecraft mc) {
        int n = 0;
        for (int row = 0; row < 2; row++)
            for (int x = 0; x < 12; x++)
                if (mc.level.getBlockEntity(O.offset(x, 1, row * 6)) instanceof GenericPipeBlockEntity be
                        && soundInstance(be) instanceof SoundInstance sound && mc.getSoundManager().isActive(sound))
                    n++;
        return n;
    }

    private void shot(ClientGameTestContext context, Driver driver, String name, double x, double y, double z, float yaw, float pitch) {
        driver.command(String.format(Locale.ROOT, "tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch));
        context.waitTicks(10);
        try {
            driver.waitForChunks();
        } catch (AssertionError e) {
            System.out.println("[pipeorgans-clienttest] Chunks did not finish rendering before " + name);
        }
        context.waitTicks(10);
        context.takeScreenshot(name);
    }

    private void lookAtItems(ClientGameTestContext context, Driver driver, String prefix) {
        List<Item> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM)
            if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(POChecks.MOD_ID))
                items.add(item);
        driver.command("gamemode survival @p");
        context.waitTicks(5);
        for (int page = 0; page * 36 < items.size(); page++) {
            driver.command("clear @p");
            for (int i = 0; i < 36 && page * 36 + i < items.size(); i++)
                driver.command("give @p " + BuiltInRegistries.ITEM.getKey(items.get(page * 36 + i)));
            context.waitTicks(15);
            context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
            context.waitTicks(10);
            context.takeScreenshot(prefix + "_items_" + page);
            context.setScreen(() -> null);
        }
        driver.command("gamemode creative @p");
    }

    private void lookAtPonder(ClientGameTestContext context) {
        List<ItemStack> subjects = List.of(AllBlocks.DIAPASON.asStack(), AllBlocks.WINDCHEST.asStack(), AllBlocks.NOTE_LINK.asStack(),
                AllBlocks.KEYBOARD_RELAY.asStack(), AllBlocks.TRACKER_BAR.asStack());
        for (int i = 0; i < subjects.size(); i++) {
            ItemStack subject = subjects.get(i);
            context.setScreen(() -> PonderUI.of(subject));
            context.waitTicks(100);
            context.takeScreenshot("ponder_" + i);
        }
        context.setScreen(() -> null);
    }
}
