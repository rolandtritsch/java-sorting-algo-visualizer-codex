interface SortView {
  void update(int[] values, int highlightLeft, int highlightRight, int pivotIndex);

  boolean isEnabled();

  static SortView noop() {
    return NoopSortView.INSTANCE;
  }
}

final class NoopSortView implements SortView {
  static final NoopSortView INSTANCE = new NoopSortView();

  private NoopSortView() {}

  @Override
  public void update(int[] values, int highlightLeft, int highlightRight, int pivotIndex) {}

  @Override
  public boolean isEnabled() {
    return false;
  }
}
