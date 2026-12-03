package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.PipeOrgans;
import com.zurrtum.create.client.catnip.render.SpriteShiftEntry;
import com.zurrtum.create.client.catnip.render.SpriteShifter;

public class AllSpriteShifts {

    public static final SpriteShiftEntry SCROLLING_MUSIC =
            SpriteShifter.get(PipeOrgans.asResource("block/tracker_bar/paper"), PipeOrgans.asResource("block/tracker_bar/paper_scroll"));

    public static void register() {
    }
}
