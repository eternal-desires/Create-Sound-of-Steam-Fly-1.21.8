package com.finchy.pipeorgans.test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * A scene check as a list of steps that run on server ticks. The same scripts run in the development game tests and
 * on the production dedicated server (where the game test framework does not exist).
 */
public final class Script {
    public interface Action {
        void run(Ctx ctx) throws Exception;
    }

    /** {@code retryTicks > 0}: the step is retried every tick until it passes or the ticks run out. */
    public record Step(String name, int waitBefore, int retryTicks, Action action) {
    }

    public record Ctx(ServerLevel level, BlockPos origin) {
        public BlockPos at(int x, int y, int z) {
            return origin.offset(x, y, z);
        }
    }

    public final String name;
    final List<Step> steps = new ArrayList<>();

    public Script(String name) {
        this.name = name;
    }

    public Script then(String name, Action action) {
        steps.add(new Step(name, 0, 0, action));
        return this;
    }

    public Script wait(int ticks, String name, Action action) {
        steps.add(new Step(name, ticks, 0, action));
        return this;
    }

    public Script until(int ticks, String name, Action action) {
        steps.add(new Step(name, 0, ticks, action));
        return this;
    }

    public int maxTicks() {
        int t = 20;
        for (Step s : steps)
            t += s.waitBefore + Math.max(1, s.retryTicks) + 1;
        return t;
    }

    public Run start(Ctx ctx) {
        return new Run(this, ctx);
    }

    public static final class Run {
        private final Script script;
        private final Ctx ctx;
        private int index;
        private int waited;
        private int tried;
        private String error;
        private Throwable lastFailure;

        Run(Script script, Ctx ctx) {
            this.script = script;
            this.ctx = ctx;
        }

        public boolean finished() {
            return error != null || index >= script.steps.size();
        }

        public String error() {
            return error;
        }

        public String state() {
            if (error != null)
                return "FAILED " + error;
            if (index >= script.steps.size())
                return "PASSED";
            return "at step '" + script.steps.get(index).name + "'" + (lastFailure != null ? " (" + lastFailure + ")" : "");
        }

        public void tick() {
            while (!finished()) {
                Step step = script.steps.get(index);
                if (waited < step.waitBefore) {
                    waited++;
                    return;
                }
                try {
                    step.action.run(ctx);
                } catch (Throwable t) {
                    lastFailure = t;
                    if (step.retryTicks > 0 && tried++ < step.retryTicks)
                        return;
                    StringWriter trace = new StringWriter();
                    t.printStackTrace(new PrintWriter(trace));
                    error = script.name + " / " + step.name + ": " + t + "\n" + trace;
                    return;
                }
                index++;
                waited = 0;
                tried = 0;
                lastFailure = null;
                if (step.retryTicks > 0 || step.waitBefore > 0)
                    return; // one timed step per tick keeps the order readable
            }
        }
    }
}
