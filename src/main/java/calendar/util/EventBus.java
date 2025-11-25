package calendar.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple event bus with subscribe / unsubscribe / publish.
 */
public class EventBus {
  private final Map<Class<?>, List<EventListener<?>>> listeners = new HashMap<>();

  /**
   * Listeners can subscribe to the event bus and listen for particular events.
   *
   * @param eventType The class of the event that the listener want to subscribe to.
   * @param listener A lambda function to handle the event.
   * @param <T> The event class.
   */
  public synchronized <T> void subscribe(Class<T> eventType, EventListener<T> listener) {
    listeners
        .computeIfAbsent(eventType, k -> new ArrayList<>())
        .add(listener);
  }

  /**
   * Remove a previously registered listener for the given event type.
   * If the listener was not registered, this is a no-op.
   *
   * This is important so dialogs can unsubscribe when disposed,
   * avoiding multiple handlers being invoked for the same event.
   */
  public synchronized <T> void unsubscribe(Class<T> eventType, EventListener<T> listener) {
    List<EventListener<?>> eventListeners = listeners.get(eventType);
    if (eventListeners == null) {
      return;
    }
    eventListeners.remove(listener);
    if (eventListeners.isEmpty()) {
      listeners.remove(eventType);
    }
  }

  /**
   * Publish an event to all listeners registered for its exact class.
   *
   * @param event the event instance
   * @param <T>   event type
   */
  @SuppressWarnings("unchecked")
  public <T> void publish(T event) {
    Class<?> eventType = event.getClass();
    List<EventListener<?>> eventListeners = listeners.get(eventType);
    if (eventListeners == null) {
      return;
    }

    for (EventListener<?> listener : eventListeners) {
      ((EventListener<T>) listener).onEvent(event);
    }
  }
}

