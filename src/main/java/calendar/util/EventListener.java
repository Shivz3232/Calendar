package calendar.util;

@FunctionalInterface
public interface EventListener<T> {
  void onEvent(T event);
}

