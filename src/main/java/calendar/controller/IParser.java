package calendar.controller;

import java.text.ParseException;
import java.util.Scanner;

public interface IParser {
  ICommand parse(Scanner scanner);
}
