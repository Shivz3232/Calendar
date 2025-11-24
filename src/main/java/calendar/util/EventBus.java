package calendar.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class represents the backbone for working with Publish-Subscribe pattern.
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
   * Publishers can use this method to push events on the bus.
   *
   * @param event The event to be pushed.
   * @param <T> Class of the event being pushed.
   */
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

