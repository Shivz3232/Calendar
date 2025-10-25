package calendar.model;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Iterator;

public class Model implements IModel {
  private final IRepository repository;

  public Model() {
    repository = new Repository();
  }

  @Override
  public IEvent createEvent(IEvent event) {
    if (repository.exists(event)) {
      throw new IllegalArgumentException("Event already exists");
    }

    repository.insert(event);

    return null;
  }

  @Override
  public IEvent updateEvent(IEvent event) {
    return null;
  }

  @Override
  public void deleteEvent(IEvent event) {
    repository.delete(event);
  }

  @Override
  public IEvent getEvent(IEvent event) {
    if (repository.exists(event)) {
      return event;
    }

    return null;
  }

  @Override
  public Iterator<IEvent> allEvents(LocalDateTime startDate, LocalDateTime endDate) {
    return repository.iterator();
  }

  @Override
  public String exportEvents(Date startDate, Date endDate) {
    return "";
  }
}
