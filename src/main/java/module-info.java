module valhallaforce {
  requires java.desktop;
  requires javafx.graphics;
  requires atlantafx.base;

  exports com.valhallaforce to javafx.graphics;
  exports com.valhallacloth to javafx.graphics;
}