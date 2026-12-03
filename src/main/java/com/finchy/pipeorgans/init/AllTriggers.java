package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.registry.PORegistration;
import net.minecraft.core.registries.BuiltInRegistries;

import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.advancement.PipeGogglesTrigger;
import com.finchy.pipeorgans.advancement.SteamBaseTrigger;
import com.finchy.pipeorgans.advancement.WaterPipeTrigger;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Define all the custom advancement triggers here
 */
public class AllTriggers {
    
    
    public static final Supplier<PipeGogglesTrigger> PIPE_GOGGLES_TRIGGER =
            PORegistration.simple(BuiltInRegistries.TRIGGER_TYPES, "pipe_goggles", PipeGogglesTrigger::new);

    public static final Supplier<SteamBaseTrigger> STEAM_BASE_TRIGGER =
            PORegistration.simple(BuiltInRegistries.TRIGGER_TYPES, "steam_base", SteamBaseTrigger::new);

    public static final Supplier<WaterPipeTrigger> WATER_PIPE_TRIGGER =
            PORegistration.simple(BuiltInRegistries.TRIGGER_TYPES, "water_pipe", WaterPipeTrigger::new);
    
    public static void register() {
    }

}

