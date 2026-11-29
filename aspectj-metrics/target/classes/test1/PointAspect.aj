aspect PointObserving {
  private Vector Point.observers = new Vector();

  public static void addObserver(Point p, Screen s) {
    p.observers.add(s);
  }
  public static void removeObserver(Point p, Screen s) {
    p.observers.remove(s);
  }

  pointcut changes(Point p): target(p) && call(void Point.set*(int));

  after(Point p): changes(p) {
    Iterator iter = p.observers.iterator();
    while ( iter.hasNext() ) {
      updateObserver(p, (Screen)iter.next());
    }
  }

  static void updateObserver(Point p, Screen s) {
    s.display(p);
  }
}


aspect PointAssertions {

  private boolean Point.assertX(int x) {
    return (x <= 100 && x >= 0);
  }
  private boolean Point.assertY(int y) {
    return (y <= 100 && y >= 0);
  }

  before(Point p, int x): target(p) && args(x) && call(void setX(int)) {
    if (!p.assertX(x))
      System.out.println("Illegal value for x"); return;
  }
  before(Point p, int y): target(p) && args(y) && call(void setY(int)) {
    if (!p.assertY(y))
      System.out.println("Illegal value for y"); return;
  }
}

aspect UnsafePoint {
  pointcut assertX(): execution(boolean Point.assertX(int)) && within(PointAssertions);

  boolean around(): assertX() {
    return true;
  }  
  boolean around(): execution(boolean Point.assertY(int)) && within(PointAssertions) {
    return true;
  }
}