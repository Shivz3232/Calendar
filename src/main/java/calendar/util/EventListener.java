package calendar.util;

/**
 * Any listener that subscribes to an event on an event bus must implement this interface at
 * their handler.
 *
 * @param <T> Class of the event subscriber want to listen for.
 */
@FunctionalInterface
public interface EventListener<T> {
  /**
   * The method that will be called to handle the said event.
   *
   * @param event An event.
   */
  void onEvent(T event);
}

