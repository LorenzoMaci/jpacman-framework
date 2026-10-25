package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.board.Unit;
import nl.tudelft.jpacman.npc.Ghost;
import nl.tudelft.jpacman.npc.ghost.Blinky;
import nl.tudelft.jpacman.sprite.AnimatedSprite;
import nl.tudelft.jpacman.sprite.PacManSprites;
import nl.tudelft.jpacman.sprite.Sprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * TESI (Fase B): regole di collisione con unita' reali. Gli stessi
 * scenari girano su entrambe le implementazioni di {@link CollisionMap}:
 * PlayerCollisions (quella usata dal gioco) e DefaultPlayerInteractionMap
 * (basata su CollisionInteractionMap, mai eseguita dalla suite
 * originale: 26 mutanti NO_COVERAGE). Bersaglio anche PlayerCollisions
 * r.24-49 e r.72.
 */
@SuppressWarnings({"magicnumber", "unchecked"})
class CollisionMapsTest {

    private Player player;
    private Pellet pellet;
    private Ghost ghost;
    private final BoardFactory boards = new BoardFactory(mock(PacManSprites.class));

    /**
     * Fornitori e non istanze: la mappa va costruita dentro il test, cosi'
     * PITest attribuisce al test l'esecuzione del costruttore (con istanze
     * create nel MethodSource i mutanti di DefaultPlayerInteractionMap
     * risultavano coperti ma non uccisi).
     */
    static Stream<Supplier<CollisionMap>> collisionMaps() {
        return Stream.of(PlayerCollisions::new, DefaultPlayerInteractionMap::new);
    }

    @BeforeEach
    void setUp() {
        Map<Direction, Sprite> sprites = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            sprites.put(d, mock(Sprite.class));
        }
        player = new Player(sprites, mock(AnimatedSprite.class));
        pellet = new Pellet(10, mock(Sprite.class));
        pellet.occupy(boards.createGround());
        ghost = new Blinky(sprites);
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void playerEatsPellet(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(player, pellet);
        assertThat(player.getScore()).isEqualTo(10);
        assertThat(pellet.hasSquare()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void pelletMovingOntoPlayerIsEaten(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(pellet, player);
        assertThat(player.getScore()).isEqualTo(10);
        assertThat(pellet.hasSquare()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void playerMovingOntoGhostDies(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(player, ghost);
        assertThat(player.isAlive()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void ghostMovingOntoPlayerKillsIt(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(ghost, player);
        assertThat(player.isAlive()).isFalse();
        assertThat(player.getScore()).isZero();
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void ghostAndPelletDoNotInteract(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(ghost, pellet);
        map.collide(pellet, ghost);
        assertThat(pellet.hasSquare()).isTrue();
        assertThat(player.isAlive()).isTrue();
    }

    @ParameterizedTest
    @MethodSource("collisionMaps")
    void ghostsDoNotHarmEachOther(Supplier<CollisionMap> maps) {
        CollisionMap map = maps.get();
        map.collide(ghost, ghost);
        map.collide(player, player);
        assertThat(player.isAlive()).isTrue();
        assertThat(player.getScore()).isZero();
    }

    @Test
    void pelletKeepsItsSpriteAndValue() {
        Sprite image = mock(Sprite.class);
        Pellet p = new Pellet(42, image);
        assertThat(p.getSprite()).isSameAs(image);
        assertThat(p.getValue()).isEqualTo(42);
    }

    // ------------------------------------- CollisionInteractionMap diretta

    @Test
    void asymmetricHandlerOnlyFiresInDeclaredOrder() {
        CollisionInteractionMap map = new CollisionInteractionMap();
        CollisionInteractionMap.CollisionHandler<Player, Pellet> handler =
            mock(CollisionInteractionMap.CollisionHandler.class);
        map.onCollision(Player.class, Pellet.class, false, handler);

        map.collide(pellet, player);
        verify(handler, never()).handleCollision(any(), any());

        map.collide(player, pellet);
        verify(handler).handleCollision(player, pellet);
    }

    @Test
    void symmetricHandlerAlsoFiresInverted() {
        CollisionInteractionMap map = new CollisionInteractionMap();
        CollisionInteractionMap.CollisionHandler<Player, Pellet> handler =
            mock(CollisionInteractionMap.CollisionHandler.class);
        map.onCollision(Player.class, Pellet.class, handler);
        map.collide(pellet, player);
        verify(handler).handleCollision(player, pellet);
    }

    @Test
    void severalHandlersForSameCollider() {
        CollisionInteractionMap map = new CollisionInteractionMap();
        CollisionInteractionMap.CollisionHandler<Player, Pellet> onPellet =
            mock(CollisionInteractionMap.CollisionHandler.class);
        CollisionInteractionMap.CollisionHandler<Player, Ghost> onGhost =
            mock(CollisionInteractionMap.CollisionHandler.class);
        map.onCollision(Player.class, Pellet.class, false, onPellet);
        map.onCollision(Player.class, Ghost.class, false, onGhost);

        map.collide(player, pellet);
        map.collide(player, ghost);

        verify(onPellet).handleCollision(player, pellet);
        verify(onGhost).handleCollision(player, ghost);
    }

    @Test
    void mostSpecificHandlerWins() {
        CollisionInteractionMap map = new CollisionInteractionMap();
        CollisionInteractionMap.CollisionHandler<Unit, Unit> generic =
            mock(CollisionInteractionMap.CollisionHandler.class);
        CollisionInteractionMap.CollisionHandler<Player, Ghost> specific =
            mock(CollisionInteractionMap.CollisionHandler.class);
        map.onCollision(Unit.class, Unit.class, false, generic);
        map.onCollision(Player.class, Ghost.class, false, specific);

        map.collide(player, ghost);   // Blinky -> Ghost (risalita della gerarchia)
        verify(specific).handleCollision(player, ghost);
        verify(generic, never()).handleCollision(any(), any());

        map.collide(ghost, pellet);   // nessun handler specifico: ricade su Unit/Unit
        verify(generic).handleCollision(ghost, pellet);
    }

    @Test
    void unknownColliderIsIgnored() {
        CollisionInteractionMap map = new CollisionInteractionMap();
        CollisionInteractionMap.CollisionHandler<Player, Pellet> handler =
            mock(CollisionInteractionMap.CollisionHandler.class);
        map.onCollision(Player.class, Pellet.class, false, handler);
        map.collide(ghost, pellet);
        map.collide(player, ghost);
        verify(handler, never()).handleCollision(any(), any());
    }
}
