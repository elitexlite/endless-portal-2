package net.lerariemann.infinity.util.registry;

import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final List<RegistrySupplier<? extends T>> entries = new ArrayList<>();
    private boolean registered;

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey) {
        this.registry = lookup(registryKey);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> Registry<T> lookup(ResourceKey<? extends Registry<T>> registryKey) {
        return (Registry<T>) BuiltInRegistries.REGISTRY.getValue((ResourceKey) registryKey);
    }

    public static <T> DeferredRegister<T> create(String modId, ResourceKey<? extends Registry<T>> registryKey) {
        return new DeferredRegister<>(registryKey);
    }

    public <S extends T> RegistrySupplier<S> register(String path, Supplier<? extends S> factory) {
        return register(InfinityMethods.getId(path), factory);
    }

    public <S extends T> RegistrySupplier<S> register(ResourceLocation id, Supplier<? extends S> factory) {
        RegistrySupplier<S> entry = new RegistrySupplier<>(id, factory, value -> register(id, value));
        entries.add(entry);
        if (registered) entry.registerValue();
        return entry;
    }

    void register(ResourceLocation id, T value) {
        Registry.register(registry, id, value);
    }

    public void register() {
        if (registered) return;
        registered = true;
        entries.forEach(RegistrySupplier::registerValue);
    }
}
