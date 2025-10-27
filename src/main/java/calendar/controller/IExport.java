package calendar.controller;

import calendar.model.IEvent;
import java.io.IOException;

public interface IExport {
  void export(Iterable<IEvent> events, String filepath) throws IOException;
}
