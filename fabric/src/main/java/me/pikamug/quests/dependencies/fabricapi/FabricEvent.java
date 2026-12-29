package me.pikamug.quests.dependencies.fabricapi;

import me.pikamug.quests.FabricQuestsPlugin;
import net.fabricmc.loader.api.FabricLoader;

import java.util.function.Function;

public final class FabricEvent<L> {

    private static final boolean FABRIC_API_PRESENT =
            FabricLoader.getInstance().isModLoaded("fabric-api-base")
                    || FabricLoader.getInstance().isModLoaded("fabric-api");

    private final Backend<L> backend;
    private final L invoker;

    public FabricEvent(final Class<L> listenerClass, final Function<L[], L> invokerFactory, final L noOpInvoker) {
        Backend<L> selected = null;
        if (FABRIC_API_PRESENT) {
            try {
                selected = FabricApiHolder.create(listenerClass, invokerFactory);
            } catch (final LinkageError | RuntimeException t) {
                if (FabricQuestsPlugin.LOGGER != null) {
                    FabricQuestsPlugin.LOGGER.warn("Failed to initialize Fabric event {}", listenerClass.getName(), t);
                }
            }
        }
        backend = selected;
        invoker = selected != null ? selected.invoker() : noOpInvoker;
    }

    public L invoker() {
        return invoker;
    }

    public void register(final L listener) {
        if (backend == null || listener == null) {
            return;
        }
        try {
            backend.register(listener);
        } catch (final Throwable t) {
            if (FabricQuestsPlugin.LOGGER != null) {
                FabricQuestsPlugin.LOGGER.warn("Failed to register listener for {}", listener.getClass().getName(), t);
            }
        }
    }

    interface Backend<L> {
        L invoker();

        void register(L listener);
    }

    private static final class FabricApiHolder {
        private static <L> Backend<L> create(final Class<L> listenerClass,
                                             final Function<L[], L> invokerFactory) {
            return new FabricApiEventBackend<>(listenerClass, invokerFactory);
        }
    }
}
