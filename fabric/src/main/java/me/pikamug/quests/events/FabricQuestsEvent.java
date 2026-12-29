/*
 * Copyright (c) PikaMug and contributors
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. 
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE 
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package me.pikamug.quests.events;

import me.pikamug.quests.dependencies.fabricapi.FabricEvent;

import java.util.function.Function;

public abstract class FabricQuestsEvent {
    public interface Listener<T extends FabricQuestsEvent> {
        void onEvent(final T event);
    }

    public FabricQuestsEvent() {
    }

    public FabricQuestsEvent(final boolean async) {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    protected static <T extends FabricQuestsEvent> FabricEvent<Listener<T>> createEvent() {
        final Listener<T> noOpInvoker = event -> {
        };
        final Function<Listener<T>[], Listener<T>> invokerFactory = listeners -> event -> {
            for (final Listener<T> listener : listeners) {
                if (listener != null) {
                    listener.onEvent(event);
                }
            }
        };
        return new FabricEvent<>((Class<Listener<T>>) (Class<?>) Listener.class, invokerFactory, noOpInvoker);
    }
}
