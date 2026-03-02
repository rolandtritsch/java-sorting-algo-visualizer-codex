import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class VisualizerTest {
  @Test
  void parseArgsParsesValidInput() {
    Visualizer.Arguments args =
        Visualizer.parseArgs(new String[] {"10", "100", "5", "--algorithm", "quick-sort"});
    assertEquals(10, args.numberOfElements);
    assertEquals(100, args.maxElementSize);
    assertEquals(5, args.delayBetweenStepsMs);
    assertEquals(false, args.guiEnabled);
    assertEquals(Visualizer.Algorithm.QUICK_SORT, args.algorithm);
  }

  @Test
  void parseArgsParsesGuiFlag() {
    Visualizer.Arguments args =
        Visualizer.parseArgs(
            new String[] {"10", "100", "5", "--gui", "--algorithm", "bubble-sort"});
    assertEquals(10, args.numberOfElements);
    assertEquals(100, args.maxElementSize);
    assertEquals(5, args.delayBetweenStepsMs);
    assertEquals(true, args.guiEnabled);
    assertEquals(Visualizer.Algorithm.BUBBLE_SORT, args.algorithm);
  }

  @Test
  void parseArgsRejectsWrongArity() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> Visualizer.parseArgs(new String[] {"1", "2", "3", "--algorithm"}));
    assertTrue(ex.getMessage().contains("Expected at least 5 arguments"));
  }

  @Test
  void parseArgsRejectsMissingAlgorithm() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> Visualizer.parseArgs(new String[] {"1", "2", "3", "--gui", "--gui"}));
    assertTrue(ex.getMessage().contains("--gui cannot be provided more than once"));
  }

  @Test
  void parseArgsRejectsUnknownAlgorithm() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> Visualizer.parseArgs(new String[] {"1", "2", "3", "--algorithm", "merge-sort"}));
    assertTrue(ex.getMessage().contains("algorithm must be one of"));
  }

  @Test
  void parseArgsRejectsUnknownFlag() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Visualizer.parseArgs(
                    new String[] {"1", "2", "3", "--algorithm", "quick-sort", "--x"}));
    assertTrue(ex.getMessage().contains("Unknown argument: --x"));
  }

  @Test
  void parseArgsRejectsNonInteger() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Visualizer.parseArgs(new String[] {"1", "abc", "2", "--algorithm", "quick-sort"}));
    assertTrue(ex.getMessage().contains("max-element-size must be an integer"));
  }

  @Test
  void parseArgsRejectsNegativeValue() {
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> Visualizer.parseArgs(new String[] {"1", "-1", "2", "--algorithm", "quick-sort"}));
    assertTrue(ex.getMessage().contains("max-element-size must be >= 0"));
  }

  @Test
  void generateRandomArrayRespectsBounds() {
    int[] values = Visualizer.generateRandomArray(200, 7, new Random(12345));
    assertEquals(200, values.length);
    for (int value : values) {
      assertTrue(value >= 0 && value <= 7);
    }
  }

  @Test
  void generateRandomArrayCanReachMaxElementSize() {
    int max = 7;
    int[] values = Visualizer.generateRandomArray(1_000, max, new Random(12345));
    boolean hasMax = false;
    for (int value : values) {
      if (value == max) {
        hasMax = true;
        break;
      }
    }
    assertTrue(hasMax, "Expected generated values to include the upper bound " + max);
  }

  @Test
  void mainPrintsUsageOnInvalidArguments() {
    String output = captureStdout(() -> Visualizer.main(new String[] {"one"}));
    assertTrue(output.contains("Expected at least 5 arguments."));
    assertTrue(output.contains("Usage: java Visualizer"));
  }

  @Test
  void mainRunsWithQuickSort() {
    String output =
        captureStdout(
            () -> Visualizer.main(new String[] {"3", "10", "0", "--algorithm", "quick-sort"}));
    assertTrue(output.contains("Pivot positioned at index"));
  }

  @Test
  void mainWithGuiFlagPrintsWarningWhenHeadless() {
    String originalHeadless = System.getProperty("java.awt.headless");
    try {
      System.setProperty("java.awt.headless", "true");
      String output =
          captureStdout(
              () ->
                  Visualizer.main(
                      new String[] {"0", "0", "0", "--algorithm", "quick-sort", "--gui"}));
      assertTrue(output.contains("WARNING: GUI visualization is unavailable in this environment."));
    } finally {
      if (originalHeadless == null) {
        System.clearProperty("java.awt.headless");
      } else {
        System.setProperty("java.awt.headless", originalHeadless);
      }
    }
  }

  @Test
  void delayWaitsWhenDelayIsPositive() {
    long startNanos = System.nanoTime();
    Visualizer.delay(20);
    long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
    assertTrue(elapsedMs >= 10, "Expected a noticeable delay, but elapsed " + elapsedMs + "ms");
  }

  @Test
  void loggerFormatsInfoAndDebugToStdout() {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    Logger logger = Visualizer.createLogger(new PrintStream(output), Level.FINE);
    logger.log(Level.INFO, "hello");
    logger.log(Level.FINE, "details");
    String logs = output.toString(StandardCharsets.UTF_8);
    assertTrue(logs.contains("INFO: hello"));
    assertTrue(logs.contains("DEBUG: details"));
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
