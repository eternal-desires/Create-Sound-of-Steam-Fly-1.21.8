package com.finchy.pipeorgans.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Supplier;

/** Holder for a registered object, filled when the object is registered (replaces Registrate's entries). */
public class RegistryEntry<R, T extends R> implements Supplier<T> {
    protected final ResourceLocation id;
    protected T value;

    public RegistryEntry(ResourceLocation id) {
        this.id = id;
    }

    void set(T value) {
        this.value = value;
    }

    @Override
    public T get() {
        return Objects.requireNonNull(value, () -> "Registry entry " + id + " is not registered yet");
    }

    public boolean isBound() {
        return value != null;
    }

    public ResourceLocation getId() {
        return id;
    }

    public boolean is(Object other) {
        return value != null && value == other;
    }
}
