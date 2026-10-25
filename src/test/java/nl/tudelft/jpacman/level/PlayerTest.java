package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.EnumMap;
import java.util.Map;

import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.sprite.AnimatedSprite;
import nl.tudelft.jpacman.sprite.Sprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): stato vivo/morto del giocatore e relative animazioni.
 * Bersaglio: Player &lt;init&gt; (r.50), setAlive (r.69-73), getSprite
 * (r.89-92), isAlive (r.59).
 */
class PlayerTest {

    private final Map<Direction, Sprite> sprites = new EnumMap<>(Direction.class);
    private final AnimatedSprite death = mock(AnimatedSprite.class);
    private Player player;

    @BeforeEach
    void setUp() {
        for (Direction d : Direction.values()) {
            sprites.put(d, mock(Sprite.class));
        }
        player = new Player(sprites, death);
    }

    @Test
    void newPlayerIsAliveWithStoppedDeathAnimation() {
        assertThat(player.isAlive()).isTrue();
        assertThat(player.getScore()).isZero();
        verify(death).setAnimating(false);
    }

    @Test
    void livingPlayerShowsDirectionalSprite() {
        assertThat(player.getSprite()).isSameAs(sprites.get(Direction.EAST));
        player.setDirection(Direction.NORTH);
        assertThat(player.getSprite()).isSameAs(sprites.get(Direction.NORTH));
    }

    @Test
    void dyingStartsDeathAnimation() {
        player.setAlive(false);
        assertThat(player.isAlive()).isFalse();
        assertThat(player.getSprite()).isSameAs(death);
        verify(death).restart();
        verify(death, times(1)).setAnimating(false);
    }

    @Test
    void revivingStopsDeathAnimation() {
        player.setAlive(false);
        player.setAlive(true);
        assertThat(player.isAlive()).isTrue();
        assertThat(player.getSprite()).isSameAs(sprites.get(Direction.EAST));
        verify(death, times(1)).restart();
        verify(death, times(2)).setAnimating(false);
    }

    @Test
    void pointsAccumulate() {
        player.addPoints(10);
        player.addPoints(5);
        assertThat(player.getScore()).isEqualTo(15);
    }
}
