package calendar.util;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PathObj {
  public static Path getPathObj(String path) {
    try {
      return Paths.get(path);
    } catch (InvalidPathException e) {
      throw new IllegalArgumentException("Invalid path");
    }
  }
}
