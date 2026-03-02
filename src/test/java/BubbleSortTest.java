import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class BubbleSortTest {
  @Test
  void bubbleSortSortsNumbers() {
    int[] values = new int[] {3, 8, 1, 5, 2, 9, 5};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    BubbleSort.bubbleSort(values, 0, logger);
    assertArrayEquals(new int[] {1, 2, 3, 5, 5, 8, 9}, values);
  }

  @Test
  void bubbleSortHandlesSingleAndEmptyArray() {
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.INFO);
    int[] single = new int[] {42};
    int[] empty = new int[] {};
    BubbleSort.bubbleSort(single, 0, logger);
    BubbleSort.bubbleSort(empty, 0, logger);
    assertArrayEquals(new int[] {42}, single);
    assertArrayEquals(new int[] {}, empty);
  }

  @Test
  void bubbleSortRejectsNullArray() {
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.INFO);
    IllegalArgumentException ex =
        assertThrows(IllegalArgumentException.class, () -> BubbleSort.bubbleSort(null, 0, logger));
    assertTrue(ex.getMessage().contains("cannot be null"));
  }

  @Test
  void mainRunsWithBubbleSort() {
    String output =
        captureStdout(
            () -> Visualizer.main(new String[] {"8", "20", "0", "--algorithm", "bubble-sort"}));
    assertTrue(output.contains("Pass completed at end index"));
  }

  private static String captureStdout(Runnable task) {
    PrintStream originalOut = System.out;
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    try {
      System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
      task.run();
      return output.toString(StandardCharsets.UTF_8);
    } finally {
      System.setOut(originalOut);
    }
  }
}
