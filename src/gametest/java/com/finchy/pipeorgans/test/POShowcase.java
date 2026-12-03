package com.finchy.pipeorgans.test;

import com.finchy.pipeorgans.content.midi.MusicRollItem;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlock;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlockEntity;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlockEntity;
import com.finchy.pipeorgans.content.windchest.WindchestBlock;
import com.finchy.pipeorgans.content.windchest.WindchestMasterBlock;
import com.finchy.pipeorgans.init.AllBlocks;
import com.finchy.pipeorgans.registry.BlockEntry;
import com.finchy.pipeorgans.util.PipePitch;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import com.zurrtum.create.content.kinetics.fan.EncasedFanBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * The scene the client test looks at: every pipe on two windchests blown by fans and powered, so they sound; Create's
 * whistle on a windchest; the MIDI machines and note links. Built by the server (singleplayer, dedicated server).
 */
public final class POShowcase {
    public static final BlockPos ORIGIN = new BlockPos(0, POProdServer.Y, -40);
    public static final String OWNER = "00000000-0000-0000-0000-000000000000";

    private POShowcase() {
    }

    static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    public static void build(ServerLevel level, BlockPos o) throws Exception {
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(16, 10, 14)))
            level.setBlock(p, p.getY() < o.getY() ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);

        List<BlockEntry<? extends GenericPipeBlock>> pipes = AllBlocks.PIPE_BLOCKS;
        for (int row = 0; row < 2; row++) {
            int z = row * 6;
            set(level, o.offset(-3, 0, z), com.zurrtum.create.AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
            set(level, o.offset(-2, 0, z), com.zurrtum.create.AllBlocks.ENCASED_FAN.defaultBlockState().setValue(EncasedFanBlock.FACING, Direction.EAST));
            set(level, o.offset(-1, 0, z), AllBlocks.WINDCHEST_MASTER.getDefaultState().setValue(WindchestMasterBlock.FACING, Direction.EAST));
            set(level, o.offset(-1, 1, z), Blocks.REDSTONE_BLOCK.defaultBlockState());
            for (int x = 0; x < 12; x++) {
                set(level, o.offset(x, 0, z), AllBlocks.WINDCHEST.getDefaultState().setValue(WindchestBlock.FACING, Direction.WEST));
                int i = row * 12 + x;
                BlockPos pipePos = o.offset(x, 1, z);
                if (i < pipes.size()) {
                    GenericPipeBlock pipe = pipes.get(i).get();
                    set(level, pipePos, pipe.defaultBlockState().setValue(GenericPipeBlock.FACING, Direction.NORTH).setValue(GenericPipeBlock.WALL, false));
                    if (!pipe.isHorizontal())
                        for (int k = 0; k < 1 + x % 3; k++)
                            pipe.incrementSize(level, pipePos, false);
                    if (x % 4 == 0 && level.getBlockEntity(pipePos) instanceof GenericPipeBlockEntity be) {
                        be.setGoggles(true);
                        be.notifyUpdate();
                    }
                } else {
                    set(level, pipePos, com.zurrtum.create.AllBlocks.STEAM_WHISTLE.defaultBlockState().setValue(WhistleBlock.WALL, false));
                }
                set(level, pipePos.north(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            }
        }
        // turn the fans so that they blow into the controllers (the direction depends on the motor)
        for (int row = 0; row < 2; row++)
            if (level.getBlockEntity(o.offset(-3, 0, row * 6)) instanceof CreativeMotorBlockEntity motor)
                motor.generatedSpeed.setValue(16);

        // MIDI machines
        int z = 11;
        POChecks.writeTestMidi(OWNER, "pipeorgans_test.mid");
        set(level, o.offset(1, 0, z), com.zurrtum.create.AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
        set(level, o.offset(2, 0, z), AllBlocks.TRACKER_BAR.getDefaultState().setValue(com.zurrtum.create.content.kinetics.base.HorizontalKineticBlock.HORIZONTAL_FACING, Direction.SOUTH));
        set(level, o.offset(4, 0, z), AllBlocks.KEYBOARD_RELAY.getDefaultState());
        set(level, o.offset(6, 0, z), AllBlocks.ROLL_PUNCHER.getDefaultState());
        set(level, o.offset(8, 0, z), com.zurrtum.create.AllBlocks.FLUID_TANK.defaultBlockState());
        set(level, o.offset(8, 1, z), AllBlocks.BASE.getDefaultState());
        set(level, o.offset(10, 0, z), Blocks.STONE.defaultBlockState());
        set(level, o.offset(10, 1, z), AllBlocks.NOTE_LINK.getDefaultState().setValue(NoteLinkBlock.FACING, Direction.UP).setValue(NoteLinkBlock.RECEIVER, false));
        set(level, o.offset(11, 0, z), Blocks.STONE.defaultBlockState());
        set(level, o.offset(11, 1, z), AllBlocks.NOTE_LINK.getDefaultState().setValue(NoteLinkBlock.FACING, Direction.UP).setValue(NoteLinkBlock.RECEIVER, true));
        for (int x : new int[] {10, 11})
            if (level.getBlockEntity(o.offset(x, 1, z)) instanceof NoteLinkBlockEntity link) {
                link.setKey(new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT));
                link.setPitch(PipePitch.fromMidiPitchNumber(67));
            }
        if (level.getBlockEntity(o.offset(2, 0, z)) instanceof TrackerBarBlockEntity bar)
            bar.inventory.setItem(0, MusicRollItem.create("pipeorgans_test.mid", OWNER));
    }

    /** Positions the client test looks at. */
    public static BlockPos pipeRow(int row) {
        return ORIGIN.offset(5, 1, row * 6);
    }
}
