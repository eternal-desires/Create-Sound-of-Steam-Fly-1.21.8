package com.finchy.pipeorgans.test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the checks on a real dedicated server with the remapped jar and Create Fly's server jar (no client classes),
 * driven from the server tick since the game test framework does not exist in production. Active only with the
 * {@code pipeorgans.prodcheck} system property:
 * <ul>
 * <li>{@code check}: runs everything, writes {@code pipeorgans-prodcheck.txt}, stops the server</li>
 * <li>{@code serve}: also builds the client test's showcase and keeps running until one visiting client leaves</li>
 * </ul>
 */
public class POProdServer implements ModInitializer {
    static final int Y = -60;
    private String mode;
    private int ticks;
    private final List<String> passed = new ArrayList<>();
    private final List<String> failures = new ArrayList<>();
    private final List<Script.Run> runs = new ArrayList<>();
    private final List<Script> scripts = new ArrayList<>();
    private boolean started, reported, visited;
    private volatile boolean visitorLeft;

    @Override
    public void onInitialize() {
        mode = System.getProperty("pipeorgans.prodcheck");
        if (mode == null)
            return;
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            server.getPlayerList().op(player.getGameProfile());
            player.setGameMode(GameType.CREATIVE);
            visited = true;
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> visitorLeft = true);
    }

    private void check(String name, POGameTests.Check check) {
        try {
            check.run();
            passed.add(name);
        } catch (Throwable t) {
            StringWriter w = new StringWriter();
            t.printStackTrace(new PrintWriter(w));
            failures.add(name + ": " + w);
        }
    }

    private void tick(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (++ticks < 40)
            return;
        if (!started) {
            started = true;
            check("mixins", () -> MixinEnvironment.getCurrentEnvironment().audit());
            check("registries", POChecks::registries);
            check("recipes", () -> POChecks.recipes(server));
            check("loot_tables", () -> POChecks.lootTables(server));
            check("advancements", () -> POChecks.advancements(server));
            check("tags", POChecks::tags);
            List<Script> all = new ArrayList<>(POChecks.scenes());
            for (int i = 0; i < all.size(); i++) {
                BlockPos origin = new BlockPos(i * 16, Y, 32);
                level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.FORCED, new net.minecraft.world.level.ChunkPos(origin), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(9, 8, 9)))
                    level.setBlock(p, p.getY() < origin.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                scripts.add(all.get(i));
                runs.add(all.get(i).start(new Script.Ctx(level, origin)));
            }
            if ("serve".equals(mode))
                check("showcase", () -> POShowcase.build(level, POShowcase.ORIGIN));
            return;
        }
        boolean allDone = true;
        for (Script.Run run : runs) {
            if (!run.finished())
                run.tick();
            allDone &= run.finished();
        }
        int limit = 40 + scripts.stream().mapToInt(Script::maxTicks).max().orElse(0) + 100;
        if ((allDone || ticks > limit) && !reported) {
            reported = true;
            for (int i = 0; i < runs.size(); i++) {
                Script.Run run = runs.get(i);
                if (run.finished() && run.error() == null)
                    passed.add(scripts.get(i).name);
                else
                    failures.add(scripts.get(i).name + ": " + run.state());
            }
            if ("check".equals(mode))
                finish(server);
        }
        if ("serve".equals(mode) && reported) {
            if (visitorLeft || ticks > 20 * 60 * 20) {
                check("visitor", () -> POChecks.check(visited, "No client visited"));
                finish(server);
            }
        }
    }

    private void finish(MinecraftServer server) {
        StringBuilder report = new StringBuilder(failures.isEmpty() ? "PASS" : "FAIL");
        report.append(" (").append(passed.size()).append(" passed, ").append(failures.size()).append(" failed)\n");
        passed.forEach(p -> report.append("  ok   ").append(p).append('\n'));
        failures.forEach(f -> report.append("  FAIL ").append(f).append('\n'));
        try {
            Files.writeString(Path.of("pipeorgans-prodcheck.txt"), report.toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        server.halt(false);
    }
}
