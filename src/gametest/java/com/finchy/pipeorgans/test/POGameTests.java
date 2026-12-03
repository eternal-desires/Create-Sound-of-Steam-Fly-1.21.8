package com.finchy.pipeorgans.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class POGameTests {

    interface Check {
        void run() throws Exception;
    }

    private static void run(GameTestHelper helper, Check check) {
        try {
            check.run();
        } catch (Throwable t) {
            helper.fail(Component.literal(String.valueOf(t)));
            return;
        }
        helper.succeed();
    }

    private static void script(GameTestHelper helper, Script script) {
        Script.Run run = script.start(new Script.Ctx(helper.getLevel(), helper.absolutePos(net.minecraft.core.BlockPos.ZERO.above())));
        helper.onEachTick(() -> {
            if (!run.finished())
                run.tick();
        });
        helper.succeedWhen(() -> {
            if (run.error() != null)
                throw new GameTestAssertException(Component.literal(run.error()), 0);
            if (!run.finished())
                throw new GameTestAssertException(Component.literal(script.name + " " + run.state()), 0);
        });
    }

    @GameTest
    public void mixinsApply(GameTestHelper helper) {
        run(helper, () -> MixinEnvironment.getCurrentEnvironment().audit());
    }

    @GameTest
    public void registries(GameTestHelper helper) {
        run(helper, POChecks::registries);
    }

    @GameTest
    public void recipes(GameTestHelper helper) {
        run(helper, () -> POChecks.recipes(helper.getLevel().getServer()));
    }

    @GameTest
    public void lootTables(GameTestHelper helper) {
        run(helper, () -> POChecks.lootTables(helper.getLevel().getServer()));
    }

    @GameTest
    public void tags(GameTestHelper helper) {
        run(helper, POChecks::tags);
    }

    @GameTest
    public void advancements(GameTestHelper helper) {
        run(helper, () -> POChecks.advancements(helper.getLevel().getServer()));
    }

    @GameTest(maxTicks = 1200)
    public void pipeExtensions(GameTestHelper helper) {
        script(helper, POChecks.pipeExtensions());
    }

    @GameTest(maxTicks = 200)
    public void boilerCountsPipes(GameTestHelper helper) {
        script(helper, POChecks.boilerCountsPipes());
    }

    @GameTest(maxTicks = 400)
    public void windchest(GameTestHelper helper) {
        script(helper, POChecks.windchest());
    }

    @GameTest(maxTicks = 300)
    public void noteLinks(GameTestHelper helper) {
        script(helper, POChecks.noteLinks());
    }

    @GameTest(maxTicks = 300)
    public void keyboardRelay(GameTestHelper helper) {
        script(helper, POChecks.keyboardRelay());
    }

    @GameTest(maxTicks = 400)
    public void trackerBar(GameTestHelper helper) {
        script(helper, POChecks.trackerBar());
    }

    @GameTest(maxTicks = 200)
    public void menus(GameTestHelper helper) {
        script(helper, POChecks.menus());
    }
}
