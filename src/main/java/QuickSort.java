import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class QuickSort {
  static void quickSort(int[] values, int delayBetweenStepsMs, Logger logger) {
    quickSort(values, delayBetweenStepsMs, logger, SortView.noop());
  }

  static void quickSort(int[] values, int delayBetweenStepsMs, Logger logger, SortView view) {
    if (values == null) {
      throw new IllegalArgumentException("Input array cannot be null.");
    }
    if (values.length < 2) {
      logger.log(Level.FINE, "Array is already sorted: " + Arrays.toString(values));
      return;
    }
    quickSort(values, 0, values.length - 1, delayBetweenStepsMs, logger, view);
  }

  static void quickSort(int[] values, int low, int high, int delayBetweenStepsMs, Logger logger) {
    quickSort(values, low, high, delayBetweenStepsMs, logger, SortView.noop());
  }

  static void quickSort(
      int[] values, int low, int high, int delayBetweenStepsMs, Logger logger, SortView view) {
    if (low >= high) {
      return;
    }

    logger.log(Level.FINE, "QuickSort range [" + low + ", " + high + "]");
    int pivotIndex = partition(values, low, high, delayBetweenStepsMs, logger, view);
    quickSort(values, low, pivotIndex - 1, delayBetweenStepsMs, logger, view);
    quickSort(values, pivotIndex + 1, high, delayBetweenStepsMs, logger, view);
  }

  static int partition(int[] values, int low, int high, int delayBetweenStepsMs, Logger logger) {
    return partition(values, low, high, delayBetweenStepsMs, logger, SortView.noop());
  }

  static int partition(
      int[] values, int low, int high, int delayBetweenStepsMs, Logger logger, SortView view) {
    int pivot = values[high];
    int i = low - 1;
    logger.log(Level.FINE, "Partitioning range [" + low + ", " + high + "] with pivot " + pivot);

    for (int j = low; j < high; j++) {
      logger.log(Level.FINE, "Comparing values[" + j + "]=" + values[j] + " with pivot " + pivot);
      if (values[j] <= pivot) {
        i++;
        swap(values, i, j, logger, view, high);
      }
      Visualizer.delay(delayBetweenStepsMs);
    }

    swap(values, i + 1, high, logger, view, high);
    logger.log(Level.INFO, "Pivot positioned at index " + (i + 1) + ": " + Arrays.toString(values));
    view.update(values, -1, -1, i + 1);
    return i + 1;
  }

  static void swap(int[] values, int left, int right, Logger logger) {
    swap(values, left, right, logger, SortView.noop(), -1);
  }

  static void swap(
      int[] values, int left, int right, Logger logger, SortView view, int pivotIndex) {
    if (left == right) {
      logger.log(Level.FINE, "Skipping swap for same index " + left);
      return;
    }
    int temp = values[left];
    values[left] = values[right];
    values[right] = temp;
    logger.log(
        Level.FINE, "Swapped indexes " + left + " and " + right + ": " + Arrays.toString(values));
    view.update(values, left, right, pivotIndex);
  }
}
