package com.valhallaforce;

import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.Objects;
import java.util.Random;

public class FlowFieldFx extends Application {

  private static final int SIDEBAR_W = 300;
  private static final int CANVAS_W = 1200;
  private static final int W = SIDEBAR_W + CANVAS_W;
  private static final int H = 900;

  private GraphicsContext g;
  
  private Color[] colors;
  private Particle[] particles;
  private FlowField field;

  private final Random random = new Random(42L);

  @Override
  public void start(Stage primaryStage) {
    Canvas canvas = new Canvas(CANVAS_W, H);
    this.g = canvas.getGraphicsContext2D();
    BorderPane root = new BorderPane(canvas);
    root.setLeft(buildControlsBox());
    Scene scene = new Scene(root, W, H, Color.BLACK);
    primaryStage.setScene(scene);
    primaryStage.setOnCloseRequest(_ -> System.exit(0));
    InputStream iconResource = Objects.requireNonNull(this.getClass().getResourceAsStream("/icon.png"));
    primaryStage.getIcons().add(new Image(iconResource));
    primaryStage.setTitle("Valhalla Force");

    String userAgentStylesheet = new PrimerDark().getUserAgentStylesheet();
    Application.setUserAgentStylesheet(userAgentStylesheet);

    primaryStage.show();

    render();
  }

  private void render() {
    int numParticles = 2500;
    int steps = 400;
    float scale = 0.0025f;
    float strength = 0.6f;

    // Background ---
    g.setFill(Color.rgb(8, 8, 16));
    g.fillRect(0, 0, CANVAS_W, H);

    this.field = new FlowField(scale, strength);

    this.colors = new Color[numParticles];
    this.particles = new Particle[numParticles];

    // Init particles
    for (int i = 0; i < numParticles; i++) {

      double hue = random.nextDouble() * 0.15 + 0.5;

      colors[i] = Color.hsb(hue * 360.0, 0.7, 1.0);

      var pos = new Vector2(
        (float) random.nextDouble() * CANVAS_W,
        (float) random.nextDouble() * H
      );

      particles[i] = new Particle(pos, new Vector2(0, 0), new Vector2(0, 0));
    }

    // Trail effect
    g.setGlobalAlpha(0.12);

    // Simulation
    for (int i = 0; i < particles.length; i++) {
      g.setStroke(colors[i]);
      g.beginPath();

      Particle particle = particles[i];

      for (int step = 0; step < steps; step++) {
        var force = field.forceAt(
          particle.position().x(),
          particle.position().y()
        );

        Particle next = particle.update(force, CANVAS_W, H);

        double movedX = Math.abs(next.position().x() - particle.position().x());
        double movedY = Math.abs(next.position().y() - particle.position().y());

        if (movedX < CANVAS_W / 2.0 && movedY < H / 2.0) {
          g.moveTo(particle.position().x(), particle.position().y());
          g.lineTo(next.position().x(), next.position().y());
        }

        particle = next;
      }

      particles[i] = particle;
      g.stroke();
    }
  }

//  private void drawStep() {
//    int width = CANVAS_W;
//    int height = H;
//
//    g.setGlobalAlpha(0.12);
//
//    for (int i = 0; i < particles.length; i++) {
//
//      Particle particle = particles[i];
//
//      var force = field.forceAt(
//        particle.position().x(),
//        particle.position().y()
//      );
//
//      Particle next = particle.update(force, width, height);
//
//      double movedX = Math.abs(next.position().x() - particle.position().x());
//      double movedY = Math.abs(next.position().y() - particle.position().y());
//
//      if (movedX < width / 2.0 && movedY < height / 2.0) {
//        g.setStroke(colors[i]);
//        g.beginPath();
//        g.moveTo(particle.position().x(), particle.position().y());
//        g.lineTo(next.position().x(), next.position().y());
//        g.stroke();
//      }
//
//      particles[i] = next;
//    }
//
//    step++;
//  }

  private static VBox buildControlsBox() {
    VBox box = new VBox();
    box.setPrefWidth(SIDEBAR_W);
    return box;
  }
}
