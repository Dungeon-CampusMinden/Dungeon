package feature.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests for {@link Glide}. */
public class GlideTest {

  /** A move that arrives during a glide carries what is left of it, and all of it runs out. */
  @Test
  public void nextMoveCarriesWhatIsLeft() {
    Glide glide = new Glide();
    glide.by(10, 0);
    glide.act(Glide.WINDOW / 2);
    assertEquals(5, glide.x(), 1e-4);

    glide.by(10, 0);
    assertEquals(15, glide.x(), 1e-4);
    glide.act(Glide.WINDOW);
    assertEquals(0, glide.x());
  }
}
