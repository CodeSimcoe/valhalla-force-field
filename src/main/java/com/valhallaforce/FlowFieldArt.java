package com.valhallaforce;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;

public class FlowFieldArt {

  void main() throws IOException {
    var width = 1600;
    var height = 1200;
    var numParticles = 2500;
    var steps = 400;
    var scale = 0.0025f;
    var strength = 0.6f;

    var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    var g = image.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(8, 8, 16));
    g.fillRect(0, 0, width, height);
    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));  // Set trail opacity

    var field = new FlowField(scale, strength);
    var random = new Random(1);
    var colors = new Color[numParticles];
    var particles = new Particle[numParticles];   // Array of non-null elements ?
    for (var i = 0; i < numParticles; i++) {
      var hue = (float) (random.nextDouble() * 0.15 + 0.5);
      colors[i] = Color.getHSBColor(hue, 0.7f, 1.0f);

      var pos = new Vector2((float) random.nextDouble() * width, (float) random.nextDouble() * height);
      particles[i] = new Particle(pos, new Vector2(0, 0), new Vector2(0, 0));
    }

    var start = System.nanoTime();

    for (var step = 0; step < steps; step++) {
      for (var i = 0; i < particles.length; i++) {
        var particle = particles[i];
        var force = field.forceAt(particle.position().x(), particle.position().y());
        var newParticle = particle.update(force, width, height);
        particles[i] = newParticle;

        var movedX = Math.abs(newParticle.position().x() - particle.position().x());
        var movedY = Math.abs(newParticle.position().y() - particle.position().y());
        if (movedX < width / 2.0 && movedY < height / 2.0) {  // did wraparound?
          g.setColor(colors[i]);
          g.drawLine(
            (int) particle.position().x(), (int) particle.position().y(),
            (int) newParticle.position().x(), (int) newParticle.position().y()
          );
        }
      }
    }

    g.dispose();
    ImageIO.write(image, "png", Path.of("flowfield.png").toFile());

    long elapsed = System.nanoTime() - start;
    IO.println("Saved flowfield.png (" + width + "x" + height + ")");
    IO.println("Generated in : " + elapsed / 1e6 + "ms");
  }
}
