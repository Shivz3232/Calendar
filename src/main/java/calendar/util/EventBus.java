package calendar.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventBus {
  private final Map<Class<?>, List<EventListener<?>>> listeners = new HashMap<>();

  public synchronized <T> void subscribe(Class<T> eventType, EventListener<T> listener) {
    listeners
        .computeIfAbsent(eventType, k -> new ArrayList<>())
        .add(listener);
  }

  public <T> void publish(T event) {
    Class<?> eventType = event.getClass();
    List<EventListener<?>> eventListeners = listeners.get(eventType);
    if (eventListeners == null) return;

    for (EventListener<?> listener : eventListeners) {
      ((EventListener<T>) listener).onEvent(event);
    }
  }
}

