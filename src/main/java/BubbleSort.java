import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BubbleSort {
  static void bubbleSort(int[] values, int delayBetweenStepsMs, Logger logger) {
    bubbleSort(values, delayBetweenStepsMs, logger, SortView.noop());
  }

  static void bubbleSort(int[] values, int delayBetweenStepsMs, Logger logger, SortView view) {
    if (values == null) {
      throw new IllegalArgumentException("Input array cannot be null.");
    }
    if (values.length < 2) {
      logger.log(Level.FINE, "Array is already sorted: " + Arrays.toString(values));
      return;
    }

    for (int end = values.length - 1; end > 0; end--) {
      boolean swapped = false;
      for (int index = 0; index < end; index++) {
        logger.log(
            Level.FINE,
            "Comparing values["
                + index
                + "]="
                + values[index]
                + " and values["
                + (index + 1)
                + "]="
                + values[index + 1]);

        if (values[index] > values[index + 1]) {
          int temp = values[index];
          values[index] = values[index + 1];
          values[index + 1] = temp;
          swapped = true;
          logger.log(
              Level.FINE,
              "Swapped indexes " + index + " and " + (index + 1) + ": " + Arrays.toString(values));
          view.update(values, index, index + 1, -1);
        }

        Visualizer.delay(delayBetweenStepsMs);
      }

      logger.log(Level.INFO, "Pass completed at end index " + end + ": " + Arrays.toString(values));
      if (!swapped) {
        break;
      }
    }
  }
}
