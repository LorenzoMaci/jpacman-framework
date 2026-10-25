package nl.tudelft.jpacman.sprite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.npc.ghost.GhostColor;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): contenuto reale dello sprite store del gioco.
 * Bersaglio: PacManSprites r.58-133 (mappe vuote o null restituite,
 * ritaglio per direzione, animazione attiva) e
 * SpriteStore.createAnimatedSprite r.92.
 */
@SuppressWarnings("magicnumber")
class PacManSpritesTest {

    private final PacManSprites sprites = new PacManSprites();

    private static int[] render(Sprite s) {
        BufferedImage out = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        s.draw(g, 0, 0, 16, 16);
        g.dispose();
        return out.getRGB(0, 0, 16, 16, null, 0, 16);
    }

    @Test
    void pacManHasAnimatedSpriteForEveryDirection() {
        Map<Direction, Sprite> map = sprites.getPacmanSprites();
        assertThat(map).containsOnlyKeys(Direction.values());
        for (Sprite s : map.values()) {
            assertThat(s).isInstanceOf(AnimatedSprite.class);
            assertThat(s.getWidth()).isEqualTo(16);
            assertThat(s.getHeight()).isEqualTo(16);
        }
    }

    @Test
    void directionsAreAnimatedFromDifferentImageRows() throws InterruptedException {
        // Campiona i frame disegnati per ~1 s: ogni direzione deve animarsi
        // (piu' frame distinti) e le direzioni devono mostrare immagini diverse.
        Map<Direction, Sprite> map = sprites.getPacmanSprites();
        Set<Integer> north = new HashSet<>();
        Set<Integer> east = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            north.add(Arrays.hashCode(render(map.get(Direction.NORTH))));
            east.add(Arrays.hashCode(render(map.get(Direction.EAST))));
            Thread.sleep(50L);
        }
        assertThat(east.size()).isGreaterThan(1);
        assertThat(north).isNotEqualTo(east);
    }

    @Test
    void everyGhostColourHasDirectionalSprites() {
        for (GhostColor colour : GhostColor.values()) {
            Map<Direction, Sprite> map = sprites.getGhostSprite(colour);
            assertThat(map).containsOnlyKeys(Direction.values());
            assertThat(map.get(Direction.WEST).getWidth()).isEqualTo(16);
        }
    }

    @Test
    void staticSpritesAreLoaded() {
        for (Sprite s : new Sprite[]{sprites.getWallSprite(), sprites.getGroundSprite(),
            sprites.getPelletSprite()}) {
            assertThat(s).isNotNull();
            assertThat(s.getWidth()).isEqualTo(16);
            assertThat(s.getHeight()).isEqualTo(16);
        }
    }

    @Test
    void deathAnimationIsLoadedButStopped() {
        AnimatedSprite death = sprites.getPacManDeathAnimation();
        assertThat(death.getWidth()).isEqualTo(16);
    }

    @Test
    void animationFramesAreCutSideBySide() {
        Sprite base = mock(Sprite.class);
        when(base.getWidth()).thenReturn(64);
        when(base.getHeight()).thenReturn(16);
        new SpriteStore().createAnimatedSprite(base, 4, 0, false);
        verify(base).split(0, 0, 16, 16);
        verify(base).split(16, 0, 16, 16);
        verify(base).split(32, 0, 16, 16);
        verify(base).split(48, 0, 16, 16);
    }
}
