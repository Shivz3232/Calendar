package calendar.model.exceptions;

public class ClashWithAnExistingEvent extends Exception {
  public ClashWithAnExistingEvent(String message) {
    super(message);
  }
}
