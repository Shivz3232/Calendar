package calendar.model.exceptions;

/**
 * This class represents clash with an existing event.
 */
public class ClashWithAnExistingEvent extends Exception {

  /**
   * Constructor for clash with an existing event.
   *
   * @param message the error message to be printed
   */
  public ClashWithAnExistingEvent(String message) {
    super(message);
  }
}
