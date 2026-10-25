package nl.tudelft.jpacman.sprite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): geometria di ImageSprite su un'immagine 4x4 con un colore
 * diverso per ogni pixel. Bersaglio: draw (r.34), split (r.40, 42),
 * withinImage (r.50).
 */
@SuppressWarnings("magicnumber")
class ImageSpriteTest {

    private BufferedImage image;
    private ImageSprite sprite;

    @BeforeEach
    void setUp() {
        image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {
                image.setRGB(x, y, colour(x, y));
            }
        }
        sprite = new ImageSprite(image);
    }

    private static int colour(int x, int y) {
        return ((40 + x * 50) << 16) | ((40 + y * 50) << 8) | 0x80;
    }

    private static int pixelOf(Sprite s) {
        BufferedImage out = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        s.draw(g, 0, 0, 1, 1);
        g.dispose();
        return out.getRGB(0, 0) & 0xFFFFFF;
    }

    @Test
    void drawScalesWholeImageIntoTarget() {
        Graphics g = mock(Graphics.class);
        sprite.draw(g, 1, 2, 3, 4);
        verify(g).drawImage(image, 1, 2, 4, 6, 0, 0, 4, 4, null);
    }

    @Test
    void splitCopiesTheRequestedPixel() {
        assertThat(pixelOf(sprite.split(2, 1, 1, 1))).isEqualTo(colour(2, 1));
        assertThat(pixelOf(sprite.split(0, 3, 1, 1))).isEqualTo(colour(0, 3));
    }

    @Test
    void splitOfWholeImageIsAnImage() {
        Sprite all = sprite.split(0, 0, 4, 4);
        assertThat(all).isInstanceOf(ImageSprite.class);
        assertThat(all.getWidth()).isEqualTo(4);
        assertThat(all.getHeight()).isEqualTo(4);
    }

    @Test
    void splitAtTheBordersIsAccepted() {
        assertThat(sprite.split(0, 0, 1, 1)).isInstanceOf(ImageSprite.class);
        assertThat(sprite.split(3, 3, 1, 1)).isInstanceOf(ImageSprite.class);
    }

    @Test
    void splitOutsideTheImageIsEmpty() {
        assertThat(sprite.split(4, 0, 1, 1)).isInstanceOf(EmptySprite.class);
        assertThat(sprite.split(0, 4, 1, 1)).isInstanceOf(EmptySprite.class);
        assertThat(sprite.split(-1, 0, 1, 1)).isInstanceOf(EmptySprite.class);
        assertThat(sprite.split(0, -1, 1, 1)).isInstanceOf(EmptySprite.class);
        assertThat(sprite.split(2, 2, 3, 1)).isInstanceOf(EmptySprite.class);
    }
}
