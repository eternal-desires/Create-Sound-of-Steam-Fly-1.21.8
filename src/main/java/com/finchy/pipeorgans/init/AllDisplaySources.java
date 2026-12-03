package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarDisplaySources.BPMSource;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarDisplaySources.FilenameSource;
import com.finchy.pipeorgans.registry.PORegistration;
import com.finchy.pipeorgans.registry.RegistryEntry;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.registry.CreateRegistries;

import java.util.function.Supplier;

public class AllDisplaySources {

    public static final RegistryEntry<DisplaySource, FilenameSource> TRACKER_BAR_FILENAME = simple("tracker_bar_filename", FilenameSource::new);
    public static final RegistryEntry<DisplaySource, BPMSource> TRACKER_BAR_BPM = simple("tracker_bar_bpm", BPMSource::new);

    private static <T extends DisplaySource> RegistryEntry<DisplaySource, T> simple(String name, Supplier<T> supplier) {
        return PORegistration.simple(CreateRegistries.DISPLAY_SOURCE, name, supplier);
    }

    public static void register() {
    }
}
