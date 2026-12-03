package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.content.midi.MusicRollItem;
import com.finchy.pipeorgans.registry.ItemEntry;
import com.finchy.pipeorgans.registry.PORegistration;
import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.world.item.Item;

public class AllItems {

    public static final ItemEntry<Item>
            BRASS_BOOT = PORegistration.item("brass_boot", Item::new),
            DARK_OAK_BOOT = PORegistration.item("dark_oak_boot", Item::new),
            COPPER_BOOT = PORegistration.item("copper_boot", Item::new),
            REINFORCED_COPPER_BOOT = PORegistration.item("reinforced_copper_boot", Item::new),
            BRASSBOUND_BOOT = PORegistration.item("brassbound_boot", Item::new),
            IRON_BOOT = PORegistration.item("iron_boot", Item::new),
            BRASS_REED = PORegistration.item("brass_reed", Item::new),
            TUNING_WIRE = PORegistration.item("tuning_wire", Item::new);

    public static final ItemEntry<MusicRollItem> MUSIC_ROLL = PORegistration.item("music_roll", MusicRollItem::new,
            p -> p.stacksTo(1));

    public static final ItemEntry<SequencedAssemblyItem>
            INCOMPLETE_TROMPETTE = sequencedPipeIngredient("incomplete_trompette"),
            INCOMPLETE_VOX_HUMANA = sequencedPipeIngredient("incomplete_vox_humana"),
            INCOMPLETE_POSAUNE = sequencedPipeIngredient("incomplete_posaune"),
            INCOMPLETE_ENGLISH_HORN = sequencedPipeIngredient("incomplete_english_horn"),
            INCOMPLETE_KRUMMHORN = sequencedPipeIngredient("incomplete_krummhorn"),
            INCOMPLETE_BASSOON = sequencedPipeIngredient("incomplete_bassoon");

    private static ItemEntry<SequencedAssemblyItem> sequencedPipeIngredient(String name) {
        return PORegistration.item(name, SequencedAssemblyItem::new);
    }

    public static void register() {
    }
}
