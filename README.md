# Sorting Visualizer Java Project

This project contains a Java program that generates a random integer array and sorts it. It can then also visualize the sorting in a bar chart.

## Prerequisites
- Java 11 or higher
- Maven 3.x
- Make

## How to Compile

To compile the project, run:

```
make compile
```

## How to Run

To run the main class (`Visualizer`), use:

```
make run
```

Arguments:
- `number-of-elements`
- `max-element-size`
- `delay-between-steps` (milliseconds)
- optional: `--gui`

Override default size/delay arguments:

```
make run ARGS="10 100 50"
```

The program logs INFO (high-level sorting steps) and DEBUG (lower-level comparison/swap details) to stdout using `java.util.logging`.

## Testing and Coverage

Run tests:

```
make test
```

Run coverage check and generate JaCoCo report:

```
make coverage
make verify-coverage
```

Run mutation check and generate PiTest report:

```
make mutation
make verify-mutation
```
