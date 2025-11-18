package calendar.controller.textual;

/**
 * Interface for a controller used by the calendar application.
 */
public interface Controller {
  /**
   * A method to start the controller.
   *
   * @param readable Source for the input.
   */
  void go(Readable readable);
}
