package me.pikamug.quests.dependencies.fabricapi;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.function.Function;

final class FabricApiEventBackend<L> implements FabricEvent.Backend<L> {

    private final Event<L> event;
    private final L invoker;

    FabricApiEventBackend(final Class<L> listenerClass, final Function<L[], L> invokerFactory) {
        event = EventFactory.createArrayBacked(listenerClass, invokerFactory);
        invoker = event.invoker();
    }

    @Override
    public L invoker() {
        return invoker;
    }

    @Override
    public void register(final L listener) {
        event.register(listener);
    }
}
