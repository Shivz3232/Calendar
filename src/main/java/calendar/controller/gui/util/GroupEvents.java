package calendar.controller.gui.util;

import calendar.model.Event;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupEvents {
  public static Map<Integer, List<Event>> group(YearMonth yearMonth, List<Event> events) {
    Map<Integer, List<Event>> groupedEvents = new HashMap<>();
    for (int i = 1; i <= yearMonth.atEndOfMonth().getDayOfMonth(); i++) {
      groupedEvents.put(i, new ArrayList<>());
    }

    for (Event event : events) {
      groupedEvents.get(event.startsAt().getDayOfMonth()).add(event);
    }

    return groupedEvents;
  }
}
