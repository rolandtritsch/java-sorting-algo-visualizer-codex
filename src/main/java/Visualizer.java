import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

public class Visualizer {
  private static final String USAGE =
      "Usage: java Visualizer <number-of-elements> <max-element-size> <delay-between-steps> "
          + "--algorithm <quick-sort|bubble-sort> [--gui]";

  public static void main(String[] args) {
    try {
      Arguments arguments = parseArgs(args);
      Logger logger = createLogger(System.out, Level.INFO);

      int[] values =
          generateRandomArray(arguments.numberOfElements, arguments.maxElementSize, new Random());
      SortView view = arguments.guiEnabled ? ArrayBarView.create(values) : SortView.noop();
      if (arguments.guiEnabled && !view.isEnabled()) {
        System.out.println("WARNING: GUI visualization is unavailable in this environment.");
      }

      logger.log(Level.FINE, "Initial array: " + Arrays.toString(values));

      if (arguments.algorithm == Algorithm.QUICK_SORT) {
        QuickSort.quickSort(values, arguments.delayBetweenStepsMs, logger, view);
      } else {
        BubbleSort.bubbleSort(values, arguments.delayBetweenStepsMs, logger, view);
      }
      view.update(values, -1, -1, -1);

      logger.log(Level.FINE, "Sorted array: " + Arrays.toString(values));
    } catch (IllegalArgumentException ex) {
      System.out.println(ex.getMessage());
      System.out.println(USAGE);
    }
  }

  static Arguments parseArgs(String[] args) {
    if (args == null || args.length < 5) {
      throw new IllegalArgumentException("Expected at least 5 arguments.");
    }

    int numberOfElements = parseNonNegative(args[0], "number-of-elements");
    int maxElementSize = parseNonNegative(args[1], "max-element-size");
    int delayBetweenStepsMs = parseNonNegative(args[2], "delay-between-steps");

    boolean guiEnabled = false;
    String algorithmName = null;

    for (int index = 3; index < args.length; index++) {
      String token = args[index];
      if ("--gui".equals(token)) {
        if (guiEnabled) {
          throw new IllegalArgumentException("--gui cannot be provided more than once.");
        }
        guiEnabled = true;
        continue;
      }

      if ("--algorithm".equals(token)) {
        if (algorithmName != null) {
          throw new IllegalArgumentException("--algorithm cannot be provided more than once.");
        }
        if (index + 1 >= args.length) {
          throw new IllegalArgumentException("--algorithm requires a value.");
        }
        algorithmName = args[++index];
        continue;
      }

      throw new IllegalArgumentException("Unknown argument: " + token);
    }

    if (algorithmName == null) {
      throw new IllegalArgumentException("Missing required flag --algorithm.");
    }

    Algorithm algorithm = Algorithm.fromCliName(algorithmName);
    if (algorithm == null) {
      throw new IllegalArgumentException("algorithm must be one of: quick-sort, bubble-sort.");
    }

    return new Arguments(
        numberOfElements, maxElementSize, delayBetweenStepsMs, guiEnabled, algorithm);
  }

  static int parseNonNegative(String value, String name) {
    try {
      int parsed = Integer.parseInt(value);
      if (parsed < 0) {
        throw new IllegalArgumentException(name + " must be >= 0.");
      }
      return parsed;
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(name + " must be an integer.");
    }
  }

  static int[] generateRandomArray(int numberOfElements, int maxElementSize, Random random) {
    int[] values = new int[numberOfElements];
    for (int i = 0; i < values.length; i++) {
      values[i] = random.nextInt(maxElementSize + 1);
    }
    return values;
  }

  static Logger createLogger(PrintStream stream, Level level) {
    Logger logger = Logger.getLogger(Visualizer.class.getName());
    logger.setUseParentHandlers(false);
    for (Handler handler : logger.getHandlers()) {
      logger.removeHandler(handler);
    }

    Formatter formatter =
        new Formatter() {
          @Override
          public String format(LogRecord record) {
            String label = record.getLevel() == Level.FINE ? "DEBUG" : record.getLevel().getName();
            return label + ": " + record.getMessage() + System.lineSeparator();
          }
        };

    StreamHandler handler =
        new StreamHandler(stream, formatter) {
          @Override
          public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush();
          }
        };
    handler.setLevel(level);

    logger.addHandler(handler);
    logger.setLevel(level);
    return logger;
  }

  static void delay(int delayBetweenStepsMs) {
    if (delayBetweenStepsMs <= 0) {
      return;
    }
    try {
      Thread.sleep(delayBetweenStepsMs);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }

  enum Algorithm {
    QUICK_SORT("quick-sort"),
    BUBBLE_SORT("bubble-sort");

    private final String cliName;

    Algorithm(String cliName) {
      this.cliName = cliName;
    }

    static Algorithm fromCliName(String value) {
      for (Algorithm algorithm : values()) {
        if (algorithm.cliName.equals(value)) {
          return algorithm;
        }
      }
      return null;
    }
  }

  static final class Arguments {
    final int numberOfElements;
    final int maxElementSize;
    final int delayBetweenStepsMs;
    final boolean guiEnabled;
    final Algorithm algorithm;

    Arguments(
        int numberOfElements,
        int maxElementSize,
        int delayBetweenStepsMs,
        boolean guiEnabled,
        Algorithm algorithm) {
      this.numberOfElements = numberOfElements;
      this.maxElementSize = maxElementSize;
      this.delayBetweenStepsMs = delayBetweenStepsMs;
      this.guiEnabled = guiEnabled;
      this.algorithm = algorithm;
    }
  }

  static final class ArrayBarView implements SortView {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 600;

    private final ArrayPanel panel;

    private ArrayBarView(ArrayPanel panel) {
      this.panel = panel;
    }

    static SortView create(int[] initialValues) {
      if (GraphicsEnvironment.isHeadless()) {
        return SortView.noop();
      }

      AtomicReference<ArrayBarView> reference = new AtomicReference<>();
      try {
        runOnEdtAndWait(
            () -> {
              JFrame frame = new JFrame("Sorting Visualization");
              frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
              frame.setResizable(false);
              frame.setExtendedState(JFrame.NORMAL);

              ArrayPanel panel = new ArrayPanel();
              panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
              frame.setContentPane(panel);
              bindExitOnEsc(frame);
              frame.addWindowListener(
                  new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                      frame.dispose();
                      System.exit(0);
                    }
                  });
              frame.pack();
              frame.setLocationRelativeTo(null);
              frame.setVisible(true);

              reference.set(new ArrayBarView(panel));
            });
      } catch (RuntimeException | Error ex) {
        return SortView.noop();
      }

      ArrayBarView view = reference.get();
      if (view == null) {
        return SortView.noop();
      }
      view.update(initialValues, -1, -1, -1);
      return view;
    }

    @Override
    public void update(int[] values, int highlightLeft, int highlightRight, int pivotIndex) {
      if (panel == null) {
        return;
      }
      int[] snapshot = Arrays.copyOf(values, values.length);
      runOnEdt(() -> panel.updateState(snapshot, highlightLeft, highlightRight, pivotIndex));
    }

    @Override
    public boolean isEnabled() {
      return panel != null;
    }

    private static void bindExitOnEsc(JFrame frame) {
      InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
      ActionMap actionMap = frame.getRootPane().getActionMap();
      inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "exit");
      actionMap.put(
          "exit",
          new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
              frame.dispose();
              System.exit(0);
            }
          });
    }

    private static void runOnEdt(Runnable task) {
      if (SwingUtilities.isEventDispatchThread()) {
        task.run();
      } else {
        SwingUtilities.invokeLater(task);
      }
    }

    private static void runOnEdtAndWait(Runnable task) {
      if (SwingUtilities.isEventDispatchThread()) {
        task.run();
        return;
      }
      try {
        SwingUtilities.invokeAndWait(task);
      } catch (Exception ex) {
        throw new IllegalStateException("Failed to initialize visualization window.", ex);
      }
    }
  }

  static final class ArrayPanel extends JPanel {
    private static final int BAR_GAP = 1;
    private static final int TOP_PADDING = 20;
    private static final int BOTTOM_PADDING = 20;
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color DEFAULT_BAR = new Color(70, 130, 180);
    private static final Color LEFT_HIGHLIGHT = new Color(50, 205, 50);
    private static final Color RIGHT_HIGHLIGHT = new Color(220, 50, 50);
    private static final Color PIVOT_HIGHLIGHT = new Color(255, 215, 0);

    private int[] values = new int[0];
    private int highlightLeft = -1;
    private int highlightRight = -1;
    private int pivotIndex = -1;

    void updateState(int[] values, int highlightLeft, int highlightRight, int pivotIndex) {
      this.values = values;
      this.highlightLeft = highlightLeft;
      this.highlightRight = highlightRight;
      this.pivotIndex = pivotIndex;
      repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
      super.paintComponent(graphics);
      graphics.setColor(BACKGROUND);
      graphics.fillRect(0, 0, getWidth(), getHeight());

      if (values.length == 0) {
        return;
      }

      int maxValue = 1;
      for (int value : values) {
        maxValue = Math.max(maxValue, value);
      }

      int chartHeight = Math.max(1, getHeight() - TOP_PADDING - BOTTOM_PADDING);
      int barWidth = Math.max(1, getWidth() / values.length);
      for (int index = 0; index < values.length; index++) {
        int barHeight = (int) Math.round((values[index] / (double) maxValue) * chartHeight);
        int x = index * barWidth;
        int y = getHeight() - BOTTOM_PADDING - barHeight;

        graphics.setColor(resolveColor(index));
        int width = Math.max(1, barWidth - BAR_GAP);
        graphics.fillRect(x, y, width, Math.max(1, barHeight));
      }
    }

    private Color resolveColor(int index) {
      if (index == highlightLeft) {
        return LEFT_HIGHLIGHT;
      }
      if (index == highlightRight) {
        return RIGHT_HIGHLIGHT;
      }
      if (index == pivotIndex) {
        return PIVOT_HIGHLIGHT;
      }
      return DEFAULT_BAR;
    }
  }
}
