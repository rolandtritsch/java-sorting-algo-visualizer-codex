import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class QuickSortTest {
  @Test
  void quickSortSortsNumbers() {
    int[] values = new int[] {3, 8, 1, 5, 2, 9, 5};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    QuickSort.quickSort(values, 0, logger);
    assertArrayEquals(new int[] {1, 2, 3, 5, 5, 8, 9}, values);
  }

  @Test
  void quickSortRangeSortsOnlySelectedSubarray() {
    int[] values = new int[] {99, 4, 3, 2, 1, 88};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    QuickSort.quickSort(values, 1, 4, 0, logger);
    assertArrayEquals(new int[] {99, 1, 2, 3, 4, 88}, values);
  }

  @Test
  void quickSortHandlesSingleAndEmptyArray() {
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.INFO);
    int[] single = new int[] {42};
    int[] empty = new int[] {};
    QuickSort.quickSort(single, 0, logger);
    QuickSort.quickSort(empty, 0, logger);
    assertArrayEquals(new int[] {42}, single);
    assertArrayEquals(new int[] {}, empty);
  }

  @Test
  void quickSortRejectsNullArray() {
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.INFO);
    IllegalArgumentException ex =
        assertThrows(IllegalArgumentException.class, () -> QuickSort.quickSort(null, 0, logger));
    assertTrue(ex.getMessage().contains("cannot be null"));
  }

  @Test
  void quickSortSortsTwoElementArray() {
    int[] values = new int[] {2, 1};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    QuickSort.quickSort(values, 0, logger);
    assertArrayEquals(new int[] {1, 2}, values);
  }

  @Test
  void swapSkipsSameIndex() {
    int[] values = new int[] {2, 1};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    QuickSort.swap(values, 1, 1, logger);
    assertArrayEquals(new int[] {2, 1}, values);
  }

  @Test
  void swapSwapsDifferentIndexes() {
    int[] values = new int[] {2, 1};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    QuickSort.swap(values, 0, 1, logger);
    assertArrayEquals(new int[] {1, 2}, values);
  }

  @Test
  void partitionTreatsValuesEqualToPivotAsLeftPartition() {
    int[] values = new int[] {2, 2};
    Logger logger =
        Visualizer.createLogger(new PrintStream(new ByteArrayOutputStream()), Level.FINE);
    int pivotIndex = QuickSort.partition(values, 0, 1, 0, logger);
    assertEquals(1, pivotIndex);
    assertArrayEquals(new int[] {2, 2}, values);
  }
}
