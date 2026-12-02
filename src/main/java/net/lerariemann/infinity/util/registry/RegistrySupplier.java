package net.lerariemann.infinity.util.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.Consumer;

public final class RegistrySupplier<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final Supplier<? extends T> factory;
    private final Consumer<? super T> registrar;
    private T value;

    RegistrySupplier(ResourceLocation id, Supplier<? extends T> factory, Consumer<? super T> registrar) {
        this.id = id;
        this.factory = factory;
        this.registrar = registrar;
    }

    @Override
    public T get() {
        if (value == null) value = Objects.requireNonNull(factory.get(), "Registry factory returned null: " + id);
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    void registerValue() {
        registrar.accept(get());
    }
}
