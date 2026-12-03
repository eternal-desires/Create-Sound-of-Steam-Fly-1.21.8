package com.finchy.pipeorgans.test;

import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.content.base.BaseBlock;
import com.finchy.pipeorgans.content.midi.MusicRollItem;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlock;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlockEntity;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayMenu;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherMenu;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarMenu;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlock;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlockEntity;
import com.finchy.pipeorgans.content.noteLink.NoteLinkSlots;
import com.finchy.pipeorgans.content.pipes.generic.GenericExtensionBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlockEntity;
import com.finchy.pipeorgans.content.windchest.WindchestBlock;
import com.finchy.pipeorgans.content.windchest.WindchestMasterBlock;
import com.finchy.pipeorgans.init.AllBlockEntities;
import com.finchy.pipeorgans.init.AllBlocks;
import com.finchy.pipeorgans.init.AllItems;
import com.finchy.pipeorgans.registry.BlockEntry;
import com.finchy.pipeorgans.util.PipePitch;
import com.google.gson.JsonParser;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.fan.EncasedFanBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Checks shared by the development game tests and the production server check. */
public final class POChecks {
    public static final String MOD_ID = PipeOrgans.MOD_ID;

    private POChecks() {
    }

    public static void check(boolean condition, String message) {
        if (!condition)
            throw new GameTestAssertException(Component.literal(message), 0);
    }

    static int count(net.minecraft.core.Registry<?> registry) {
        int n = 0;
        for (ResourceLocation id : registry.keySet())
            if (id.getNamespace().equals(MOD_ID))
                n++;
        return n;
    }

    /** 7 machines + 21 pipes with 21 extensions (Oktav and Untersatz are disabled upstream); 28 block items + 15 items; 5 + 21 block entity types. */
    public static void registries() {
        check(count(BuiltInRegistries.BLOCK) == 49, "Expected 49 blocks, found " + count(BuiltInRegistries.BLOCK));
        check(count(BuiltInRegistries.ITEM) == 43, "Expected 43 items, found " + count(BuiltInRegistries.ITEM));
        check(count(BuiltInRegistries.BLOCK_ENTITY_TYPE) == 26, "Expected 26 block entity types, found " + count(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        check(count(BuiltInRegistries.SOUND_EVENT) >= 100, "Expected the pipe samples, found " + count(BuiltInRegistries.SOUND_EVENT) + " sound events");
        check(count(BuiltInRegistries.TRIGGER_TYPES) == 3, "Expected 3 advancement triggers");
        check(count(BuiltInRegistries.PARTICLE_TYPE) == 1, "Expected the haunted jet particle");
        check(count(BuiltInRegistries.DATA_COMPONENT_TYPE) == 2, "Expected 2 data components");
        check(BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(PipeOrgans.asResource("pipe_organs")), "Creative tab missing");
        check(count(com.zurrtum.create.api.registry.CreateRegistries.MENU_TYPE) == 3, "Expected 3 menu types");
        check(count(com.zurrtum.create.api.registry.CreateRegistries.DISPLAY_SOURCE) == 2, "Expected 2 display sources");
        check(AllBlockEntities.PIPE_BLOCK_ENTITIES.size() == 21 && AllBlocks.PIPE_BLOCKS.size() == 21, "Expected 21 pipe kinds");
        // translation key of block items stays block.pipeorgans.* (1.21.2+ items need useBlockDescriptionPrefix)
        check(AllBlocks.DIAPASON.asItem().getDescriptionId().equals("block.pipeorgans.diapason"), "Pipe item has the translation key " + AllBlocks.DIAPASON.asItem().getDescriptionId());
        check(AllItems.MUSIC_ROLL.get().getDefaultMaxStackSize() == 1, "Music rolls stack");
    }

    public static Map<ResourceLocation, Resource> files(MinecraftServer server, String dir) {
        return server.getResourceManager().listResources(dir, id -> id.getNamespace().equals(MOD_ID) && id.getPath().endsWith(".json"));
    }

    static ResourceLocation idOf(ResourceLocation file, String dir) {
        String path = file.getPath();
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path.substring(dir.length() + 1, path.length() - ".json".length()));
    }

    public static void recipes(MinecraftServer server) throws Exception {
        Map<ResourceLocation, Resource> files = files(server, "recipe");
        check(files.size() == 39, "Expected 39 recipe files, found " + files.size());
        List<String> missing = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> e : files.entrySet()) {
            try (Reader reader = e.getValue().openAsReader()) {
                JsonParser.parseReader(reader);
            }
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, idOf(e.getKey(), "recipe"));
            if (server.getRecipeManager().byKey(key).isEmpty())
                missing.add(key.location().toString());
        }
        check(missing.isEmpty(), "Recipes that did not load: " + missing);
    }

    public static void lootTables(MinecraftServer server) {
        Map<ResourceLocation, Resource> files = files(server, "loot_table");
        check(files.size() == 49, "Expected 49 loot tables, found " + files.size());
        List<String> missing = new ArrayList<>();
        for (ResourceLocation file : files.keySet()) {
            ResourceLocation id = idOf(file, "loot_table");
            LootTable table = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
            // the extensions intentionally drop nothing (empty table), everything else must have a pool
            if (table == LootTable.EMPTY && !id.getPath().endsWith("_extension"))
                missing.add(id.toString());
        }
        check(missing.isEmpty(), "Loot tables that did not load: " + missing);
        for (Block block : modBlocks())
            check(block.getLootTable().isPresent(), "No loot table key for " + block);
    }

    public static void advancements(MinecraftServer server) {
        Map<ResourceLocation, Resource> files = files(server, "advancement");
        check(files.size() == 26, "Expected 26 advancements, found " + files.size());
        List<String> missing = new ArrayList<>();
        for (ResourceLocation file : files.keySet()) {
            ResourceLocation id = idOf(file, "advancement");
            if (server.getAdvancements().get(id) == null)
                missing.add(id.toString());
        }
        check(missing.isEmpty(), "Advancements that did not load: " + missing);
    }

    /** The mod's additions to shared tags load (a single missing entry drops the whole tag). */
    public static void tags() {
        check(AllBlocks.DIAPASON.getDefaultState().is(com.zurrtum.create.AllBlockTags.BRITTLE), "create:brittle did not load with the pipes");
        check(AllBlocks.NOTE_LINK.getDefaultState().is(com.zurrtum.create.AllBlockTags.BRITTLE), "Note link is not brittle");
        check(com.zurrtum.create.AllBlocks.REDSTONE_LINK.defaultBlockState().is(com.zurrtum.create.AllBlockTags.BRITTLE), "Create's own brittle entries are gone");
        check(AllBlocks.BASE.getDefaultState().is(com.finchy.pipeorgans.init.AllTags.AllBlockTags.VALID_WHISTLE.tag), "valid_whistle did not load");
        check(AllBlocks.DIAPASON.getDefaultState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "mineable/pickaxe did not load");
        check(AllBlocks.GEDECKT.getDefaultState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE), "mineable/axe did not load");
    }

    public static List<Block> modBlocks() {
        List<Block> blocks = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK)
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(MOD_ID))
                blocks.add(block);
        return blocks;
    }

    // ---- scenes ----

    static void set(Script.Ctx c, BlockPos pos, BlockState state) {
        c.level().setBlock(pos, state, 3);
    }

    static BlockState pipeState(Block pipe, Direction facing) {
        return pipe.defaultBlockState().setValue(GenericPipeBlock.FACING, facing).setValue(GenericPipeBlock.WALL, false);
    }

    @SuppressWarnings("unchecked")
    static <T extends BlockEntity> T be(Script.Ctx c, BlockPos pos, Class<T> type) {
        BlockEntity be = c.level().getBlockEntity(pos);
        check(type.isInstance(be), "Expected " + type.getSimpleName() + " at " + pos + ", found " + be);
        return (T) be;
    }

    static void clear(Script.Ctx c, int sx, int sy, int sz) {
        for (BlockPos p : BlockPos.betweenClosed(c.at(0, 0, 0), c.at(sx, sy, sz)))
            c.level().setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
    }

    /** Every pipe kind on a fluid tank: placement, three extensions, pitch from the scheduled update, save/load. */
    public static Script pipeExtensions() {
        Script s = new Script("pipe_extensions");
        s.then("all pipes listed", c -> check(AllBlocks.PIPE_BLOCKS.size() == 21, "Expected 21 pipes"));
        for (BlockEntry<? extends GenericPipeBlock> entry : AllBlocks.PIPE_BLOCKS) {
            String n = entry.getId().getPath();
            BlockPos tank = new BlockPos(3, 0, 3), pipe = new BlockPos(3, 1, 3);
            s.then(n + " placed", c -> {
                clear(c, 7, 6, 7);
                set(c, c.at(3, 0, 3), com.zurrtum.create.AllBlocks.FLUID_TANK.defaultBlockState());
                BlockState state = pipeState(entry.get(), Direction.NORTH);
                check(state.canSurvive(c.level(), c.origin().offset(pipe)), n + " cannot stand on a fluid tank");
                set(c, c.origin().offset(pipe), state);
                for (int i = 0; i < 3; i++)
                    entry.get().incrementSize(c.level(), c.origin().offset(pipe), false);
            });
            s.until(10, n + " pitch", c -> {
                GenericPipeBlockEntity be = be(c, c.origin().offset(pipe), GenericPipeBlockEntity.class);
                check(be.pitch == 3, n + " has pitch " + be.pitch + " after 3 extensions");
                Direction out = entry.get().getExtensionDirection(c.level().getBlockState(c.origin().offset(pipe)));
                BlockState ext = c.level().getBlockState(c.origin().offset(pipe).relative(out));
                check(ext.getBlock() instanceof GenericExtensionBlock<?>, n + " has no extension next to it, found " + ext);
                // pipes and extensions count as attached for contraptions (upstream fix after 0.9.2.1)
                check(BlockMovementChecks.isBlockAttachedTowards(c.level().getBlockState(c.origin().offset(pipe)), c.level(), c.origin().offset(pipe), Direction.DOWN),
                        n + " is not attached to its tank for contraptions");
                var tag = be.saveWithFullMetadata(c.level().registryAccess());
                BlockEntity loaded = BlockEntity.loadStatic(c.origin().offset(pipe), be.getBlockState(), tag, c.level().registryAccess());
                check(loaded instanceof GenericPipeBlockEntity p && p.pitch == 3, n + " does not keep its pitch through save/load");
            });
        }
        return s.then("cleanup", c -> clear(c, 7, 6, 7));
    }

    /** A pipe on a fluid tank counts as a whistle of the boiler (BoilerDataEvaluateMixin). */
    public static Script boilerCountsPipes() {
        return new Script("boiler_counts_pipes")
                .then("build", c -> {
                    set(c, c.at(1, 0, 1), com.zurrtum.create.AllBlocks.FLUID_TANK.defaultBlockState());
                    set(c, c.at(1, 1, 1), pipeState(AllBlocks.DIAPASON.get(), Direction.NORTH));
                    set(c, c.at(2, 0, 1), AllBlocks.BASE.getDefaultState().setValue(BaseBlock.WALL, true).setValue(BaseBlock.FACING, Direction.WEST));
                })
                .until(10, "boiler sees the pipe and the base", c -> {
                    FluidTankBlockEntity tank = be(c, c.at(1, 0, 1), FluidTankBlockEntity.class).getControllerBE();
                    tank.boiler.evaluate(tank);
                    check(tank.boiler.attachedWhistles == 2, "Boiler counts " + tank.boiler.attachedWhistles + " whistles, expected the pipe and the base");
                });
    }

    /**
     * Windchest: a creative motor drives a fan into the windchest controller, which is powered; a pipe on the windchest
     * sounds when it gets a redstone signal. Create's own steam whistle stands on a windchest too (WhistleBlockMixin).
     */
    public static Script windchest() {
        return new Script("windchest")
                .then("build", c -> {
                    set(c, c.at(0, 1, 2), com.zurrtum.create.AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
                    set(c, c.at(1, 1, 2), com.zurrtum.create.AllBlocks.ENCASED_FAN.defaultBlockState().setValue(EncasedFanBlock.FACING, Direction.EAST));
                    set(c, c.at(2, 1, 2), AllBlocks.WINDCHEST_MASTER.getDefaultState().setValue(WindchestMasterBlock.FACING, Direction.EAST));
                    set(c, c.at(3, 1, 2), AllBlocks.WINDCHEST.getDefaultState().setValue(WindchestBlock.FACING, Direction.WEST));
                    set(c, c.at(4, 1, 2), AllBlocks.WINDCHEST.getDefaultState().setValue(WindchestBlock.FACING, Direction.WEST));
                    set(c, c.at(3, 2, 2), pipeState(AllBlocks.GEDECKT.get(), Direction.NORTH));
                    BlockState whistle = com.zurrtum.create.AllBlocks.STEAM_WHISTLE.defaultBlockState().setValue(WhistleBlock.WALL, false);
                    check(whistle.canSurvive(c.level(), c.at(4, 2, 2)), "Create's steam whistle cannot stand on a windchest");
                    set(c, c.at(4, 2, 2), whistle);
                    set(c, c.at(2, 2, 2), Blocks.REDSTONE_BLOCK.defaultBlockState()); // powers the controller
                    set(c, c.at(3, 3, 2), Blocks.REDSTONE_BLOCK.defaultBlockState()); // powers the pipe
                })
                .until(60, "controller windy", c -> {
                    BlockState master = c.level().getBlockState(c.at(2, 1, 2));
                    if (!master.getValue(WindchestMasterBlock.WINDY)) {
                        // the fan must blow into the controller; turn the motor around if this direction sucks
                        CreativeMotorBlockEntity motor = be(c, c.at(0, 1, 2), CreativeMotorBlockEntity.class);
                        if (motor.generatedSpeed.getValue() > 0 && c.level().getGameTime() % 20 == 0)
                            motor.generatedSpeed.setValue(-16);
                    }
                    check(master.getValue(WindchestMasterBlock.WINDY), "Windchest controller is not windy, fan speed "
                            + be(c, c.at(1, 1, 2), KineticBlockEntity.class).getSpeed());
                })
                .then("log fan direction", c -> System.out.println("[pipeorgans-test] windchest controller windy with motor speed "
                        + be(c, c.at(0, 1, 2), CreativeMotorBlockEntity.class).generatedSpeed.getValue()))
                .until(20, "windchests powered and active", c -> {
                    check(c.level().getBlockState(c.at(2, 1, 2)).getValue(WindchestMasterBlock.POWERED), "Controller not powered");
                    BlockState chest = c.level().getBlockState(c.at(3, 1, 2));
                    check(chest.getValue(WindchestBlock.POWERED), "Windchest not powered");
                    WindchestBlock block = (WindchestBlock) chest.getBlock();
                    check(block.isMasterActive(c.level(), Direction.WEST, c.at(3, 1, 2)), "Windchest does not see an active controller");
                    check(block.isMasterActive(c.level(), Direction.WEST, c.at(4, 1, 2)), "Second windchest does not see the controller");
                    check(c.level().getBlockState(c.at(3, 2, 2)).getValue(GenericPipeBlock.POWERED), "Pipe on the windchest is not powered");
                    check(c.level().getBlockState(c.at(4, 2, 2)).is(com.zurrtum.create.AllBlocks.STEAM_WHISTLE), "Steam whistle fell off the windchest");
                })
                .then("goggles on the pipe", c -> {
                    FakePlayer player = FakePlayer.get(c.level());
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(com.zurrtum.create.AllItems.GOGGLES));
                    BlockPos pos = c.at(3, 2, 2);
                    c.level().getBlockState(pos).useItemOn(player.getMainHandItem(), c.level(), player, InteractionHand.MAIN_HAND,
                            new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
                    check(be(c, pos, GenericPipeBlockEntity.class).hasGoggles(), "Goggles did not go onto the pipe");
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                });
    }

    static BlockState noteLink(boolean receiver) {
        return AllBlocks.NOTE_LINK.getDefaultState().setValue(NoteLinkBlock.FACING, Direction.UP).setValue(NoteLinkBlock.RECEIVER, receiver);
    }

    /** A transmitter's signal reaches a receiver of the same key and pitch only (RedstoneLinkNetworkHandlerMixin). */
    public static Script noteLinks() {
        PipePitch pitch = PipePitch.fromMidiPitchNumber(64);
        return new Script("note_links")
                .then("build", c -> {
                    for (int x : new int[] {1, 3, 5})
                        set(c, c.at(x, 0, 1), Blocks.STONE.defaultBlockState());
                    set(c, c.at(1, 1, 1), noteLink(false));
                    set(c, c.at(3, 1, 1), noteLink(true));
                    set(c, c.at(5, 1, 1), noteLink(true));
                })
                .wait(2, "frequencies", c -> {
                    for (int x : new int[] {1, 3, 5}) {
                        NoteLinkBlockEntity be = be(c, c.at(x, 1, 1), NoteLinkBlockEntity.class);
                        be.setKey(new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT));
                        be.setPitch(x == 5 ? pitch.next() : pitch);
                    }
                    set(c, c.at(0, 1, 1), Blocks.REDSTONE_BLOCK.defaultBlockState());
                })
                .until(40, "receiver powered", c -> {
                    check(c.level().getBlockState(c.at(3, 1, 1)).getValue(NoteLinkBlock.POWERED), "Receiver of the same frequency is not powered");
                    check(!c.level().getBlockState(c.at(5, 1, 1)).getValue(NoteLinkBlock.POWERED), "Receiver of another pitch is powered");
                })
                .then("key slot hit test and right click", c -> {
                    BlockPos pos = c.at(5, 1, 1);
                    BlockState state = c.level().getBlockState(pos);
                    Vec3 hit = Vec3.atLowerCornerOf(pos).add(NoteLinkSlots.keySlotOffset(state));
                    FakePlayer player = FakePlayer.get(c.level());
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.DIAMOND));
                    var result = com.finchy.pipeorgans.content.noteLink.NoteLinkHandler.onBlockActivated(player, c.level(), InteractionHand.MAIN_HAND,
                            new BlockHitResult(hit, Direction.UP, pos, false));
                    check(result.consumesAction(), "Right click on the key slot was not handled: " + result);
                    check(be(c, pos, NoteLinkBlockEntity.class).getKey().is(net.minecraft.world.item.Items.DIAMOND), "Key slot did not take the item");
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                });
    }

    /** A MIDI note on a keyboard relay reaches the note link of its pitch, and stops with the note off. */
    public static Script keyboardRelay() {
        PipePitch pitch = PipePitch.fromMidiPitchNumber(60);
        return new Script("keyboard_relay")
                .then("build", c -> {
                    set(c, c.at(1, 1, 1), AllBlocks.KEYBOARD_RELAY.getDefaultState());
                    set(c, c.at(3, 0, 1), Blocks.STONE.defaultBlockState());
                    set(c, c.at(3, 1, 1), noteLink(true));
                })
                .wait(2, "receiver frequency", c -> {
                    NoteLinkBlockEntity be = be(c, c.at(3, 1, 1), NoteLinkBlockEntity.class);
                    be.setKey(ItemStack.EMPTY); // channel 1 of a fresh relay has no key item
                    be.setPitch(pitch);
                })
                .wait(2, "note on", c -> be(c, c.at(1, 1, 1), KeyboardRelayBlockEntity.class)
                        .handleMidiMessage(new ShortMessage(ShortMessage.NOTE_ON, 0, 60, 100)))
                .until(20, "note sounds", c -> {
                    check(c.level().getBlockState(c.at(1, 1, 1)).getValue(KeyboardRelayBlock.TRANSMITTING), "Relay does not show it is transmitting");
                    check(c.level().getBlockState(c.at(3, 1, 1)).getValue(NoteLinkBlock.POWERED), "Note link of middle C is not powered");
                })
                .then("note off", c -> be(c, c.at(1, 1, 1), KeyboardRelayBlockEntity.class)
                        .handleMidiMessage(new ShortMessage(ShortMessage.NOTE_OFF, 0, 60, 0)))
                .until(20, "note stops", c ->
                        check(!c.level().getBlockState(c.at(3, 1, 1)).getValue(NoteLinkBlock.POWERED), "Note link stays powered after the note off"));
    }

    static void writeTestMidi(String owner, String name) throws Exception {
        Sequence sequence = new Sequence(Sequence.PPQ, 480);
        Track track = sequence.createTrack();
        track.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, 0, 19, 0), 0)); // church organ
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, 0, 67, 100), 0));
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, 0, 67, 0), 4800));
        Path dir = Path.of("midi_files", "uploaded", owner);
        Files.createDirectories(dir);
        MidiSystem.write(sequence, 0, dir.resolve(name).toFile());
    }

    /** A music roll of an uploaded MIDI file plays from a turning tracker bar into note links. */
    public static Script trackerBar() {
        PipePitch pitch = PipePitch.fromMidiPitchNumber(67);
        String owner = "00000000-0000-0000-0000-000000000000";
        return new Script("tracker_bar")
                .then("build", c -> {
                    writeTestMidi(owner, "pipeorgans_test.mid");
                    // facing north: the shaft runs east-west
                    set(c, c.at(2, 1, 1), AllBlocks.TRACKER_BAR.getDefaultState());
                    set(c, c.at(1, 1, 1), com.zurrtum.create.AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
                    set(c, c.at(5, 0, 1), Blocks.STONE.defaultBlockState());
                    set(c, c.at(5, 1, 1), noteLink(true));
                })
                .wait(2, "roll in", c -> {
                    NoteLinkBlockEntity link = be(c, c.at(5, 1, 1), NoteLinkBlockEntity.class);
                    link.setKey(ItemStack.EMPTY);
                    link.setPitch(pitch);
                    TrackerBarBlockEntity bar = be(c, c.at(2, 1, 1), TrackerBarBlockEntity.class);
                    bar.inventory.setItem(0, MusicRollItem.create("pipeorgans_test.mid", owner));
                    check(bar.getButtonsEnabled(), "Tracker bar did not load the music roll");
                })
                .until(40, "turning", c -> check(be(c, c.at(2, 1, 1), TrackerBarBlockEntity.class).getSpeed() != 0, "Tracker bar does not turn"))
                .then("play", c -> be(c, c.at(2, 1, 1), TrackerBarBlockEntity.class).pressTogglePlayButton())
                .until(40, "note from the roll sounds", c ->
                        check(c.level().getBlockState(c.at(5, 1, 1)).getValue(NoteLinkBlock.POWERED), "Note link of the roll's note is not powered"))
                .then("stop", c -> be(c, c.at(2, 1, 1), TrackerBarBlockEntity.class).pressStopButton())
                .until(20, "stopped", c ->
                        check(!c.level().getBlockState(c.at(5, 1, 1)).getValue(NoteLinkBlock.POWERED), "Note keeps sounding after stop"));
    }

    /** The three menus open for a player (Create Fly menu types) and the tracker bar drops its roll when broken. */
    public static Script menus() {
        return new Script("menus")
                .then("build", c -> {
                    set(c, c.at(1, 1, 1), AllBlocks.TRACKER_BAR.getDefaultState());
                    set(c, c.at(3, 1, 1), AllBlocks.KEYBOARD_RELAY.getDefaultState());
                    set(c, c.at(5, 1, 1), AllBlocks.ROLL_PUNCHER.getDefaultState());
                })
                .then("open", c -> {
                    FakePlayer player = FakePlayer.get(c.level());
                    player.setPos(Vec3.atCenterOf(c.at(3, 1, 3)));
                    be(c, c.at(1, 1, 1), TrackerBarBlockEntity.class).openHandledScreen(player);
                    check(player.containerMenu instanceof TrackerBarMenu, "Tracker bar menu did not open: " + player.containerMenu);
                    player.closeContainer();
                    be(c, c.at(3, 1, 1), KeyboardRelayBlockEntity.class).openHandledScreen(player);
                    check(player.containerMenu instanceof KeyboardRelayMenu, "Keyboard relay menu did not open: " + player.containerMenu);
                    player.closeContainer();
                    be(c, c.at(5, 1, 1), com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherBlockEntity.class).openHandledScreen(player);
                    check(player.containerMenu instanceof RollPuncherMenu, "Roll puncher menu did not open: " + player.containerMenu);
                    player.closeContainer();
                })
                .then("break", c -> {
                    be(c, c.at(1, 1, 1), TrackerBarBlockEntity.class).inventory.setItem(0, MusicRollItem.create("x.mid", "y"));
                    c.level().destroyBlock(c.at(1, 1, 1), false);
                })
                // retried: on a fresh dedicated server the chunk may not hold entities in the first ticks yet
                .until(100, "roll dropped", c -> {
                    var items = c.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                            new net.minecraft.world.phys.AABB(c.at(1, 1, 1)).inflate(2));
                    check(items.stream().anyMatch(e -> e.getItem().is(AllItems.MUSIC_ROLL.get())), "Broken tracker bar did not drop its roll");
                    items.forEach(net.minecraft.world.entity.Entity::discard);
                });
    }

    public static List<Script> scenes() {
        return List.of(pipeExtensions(), boilerCountsPipes(), windchest(), noteLinks(), keyboardRelay(), trackerBar(), menus());
    }
}
