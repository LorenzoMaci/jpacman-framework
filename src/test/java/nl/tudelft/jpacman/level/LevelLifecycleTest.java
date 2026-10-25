package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.Board;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.board.Square;
import nl.tudelft.jpacman.npc.Ghost;
import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): ciclo di vita del livello con oggetti reali (niente mock
 * di Board/Square). Bersaglio: sopravvissuti di Level su move/start
 * (updateObservers r.193, 208), stop (stopNPCs r.221), startNPCs (r.234),
 * updateObservers (levelLost r.268, levelWon r.273), isAnyPlayerAlive
 * (r.291), remainingPellets (r.302, 305) e NpcMoveTask.run (r.348-349).
 */
@SuppressWarnings({"magicnumber", "PMD.TooManyMethods"})
class LevelLifecycleTest {

    private static final PacManSprites SPRITES = new PacManSprites();

    private MapParser parser;
    private PlayerFactory playerFactory;
    private Level level;
    private final Level.LevelObserver observer = mock(Level.LevelObserver.class);

    @BeforeEach
    void setUp() {
        parser = new MapParser(new LevelFactory(SPRITES, new GhostFactory(SPRITES)),
            new BoardFactory(SPRITES));
        playerFactory = new PlayerFactory(SPRITES);
    }

    @AfterEach
    void tearDown() {
        if (level != null) {
            level.stop();
        }
    }

    private Level parse(String... rows) {
        return parser.parseMap(Lists.newArrayList(rows));
    }

    /** Livello costruito a mano con un fantasma di test gia' piazzato. */
    private Level levelWith(Ghost ghost, int gx, int gy, int px, int py, String... rows) {
        Board board = parse(rows).getBoard();
        ghost.occupy(board.squareAt(gx, gy));
        List<Square> starts = Lists.newArrayList(board.squareAt(px, py));
        return new Level(board, Lists.newArrayList(ghost), starts, new PlayerCollisions());
    }

    private Player registerPlayer(Level lvl) {
        Player player = playerFactory.createPacMan();
        lvl.registerPlayer(player);
        return player;
    }

    @Test
    void eatingLastPelletWinsTheLevel() {
        level = parse("#####", "#P. #", "#####");
        Player player = registerPlayer(level);
        level.addObserver(observer);
        level.start();
        verify(observer, never()).levelWon();

        level.move(player, Direction.EAST);

        assertThat(player.getScore()).isEqualTo(10);
        assertThat(level.remainingPellets()).isZero();
        verify(observer).levelWon();
        verify(observer, never()).levelLost();
    }

    @Test
    void startingLevelWithoutPelletsIsImmediatelyWon() {
        level = parse("####", "#P #", "####");
        registerPlayer(level);
        level.addObserver(observer);
        level.start();
        verify(observer).levelWon();
    }

    @Test
    void meetingGhostLosesTheLevel() {
        CountingGhost ghost = new CountingGhost(null, 100_000);
        level = levelWith(ghost, 2, 1, 1, 1, "#######", "#   #.#", "#######");
        Player player = registerPlayer(level);
        level.addObserver(observer);
        level.start();

        level.move(player, Direction.EAST);

        assertThat(player.isAlive()).isFalse();
        assertThat(level.isAnyPlayerAlive()).isFalse();
        verify(observer).levelLost();
        verify(observer, never()).levelWon();
    }

    @Test
    void removedObserverIsNotNotified() {
        level = parse("#####", "#P. #", "#####");
        Player player = registerPlayer(level);
        level.addObserver(observer);
        level.removeObserver(observer);
        level.start();
        level.move(player, Direction.EAST);
        verify(observer, never()).levelWon();
    }

    @Test
    void moveIsIgnoredWhenLevelNotStarted() {
        level = parse("#####", "#P. #", "#####");
        Player player = registerPlayer(level);
        Square start = player.getSquare();
        level.move(player, Direction.EAST);
        assertThat(player.getSquare()).isSameAs(start);
        assertThat(player.getScore()).isZero();
    }

    @Test
    void moveIntoWallOnlyChangesDirection() {
        level = parse("#####", "#P. #", "#####");
        Player player = registerPlayer(level);
        Square start = player.getSquare();
        level.start();
        level.move(player, Direction.NORTH);
        assertThat(player.getSquare()).isSameAs(start);
        assertThat(player.getDirection()).isEqualTo(Direction.NORTH);
    }

    @Test
    void alivenessOfPlayers() {
        level = parse("#####", "#P. #", "#####");
        assertThat(level.isAnyPlayerAlive()).isFalse();
        Player player = registerPlayer(level);
        assertThat(level.isAnyPlayerAlive()).isTrue();
        player.setAlive(false);
        assertThat(level.isAnyPlayerAlive()).isFalse();
    }

    @Test
    void remainingPelletsAreCounted() {
        level = parse("#######", "#P.. .#", "#######");
        assertThat(level.remainingPellets()).isEqualTo(3);
    }

    @Test
    void npcIsMovedByTheScheduler() throws InterruptedException {
        CountingGhost ghost = new CountingGhost(Direction.EAST, 100);
        level = levelWith(ghost, 1, 1, 1, 1, "##########", "#        #", "##########");
        Square start = ghost.getSquare();
        level.start();
        Thread.sleep(600L);
        level.stop();
        assertThat(ghost.getCalls()).isPositive();
        assertThat(ghost.getSquare()).isNotSameAs(start);
    }

    @Test
    void firstNpcMoveHappensAfterHalfAnInterval() throws InterruptedException {
        // Intervallo 1000 ms: la prima mossa e' pianificata a ~500 ms.
        CountingGhost ghost = new CountingGhost(Direction.EAST, 1000);
        level = levelWith(ghost, 1, 1, 1, 1, "##########", "#        #", "##########");
        level.start();
        Thread.sleep(1200L);
        level.stop();
        assertThat(ghost.getCalls()).isPositive();
    }

    @Test
    void stoppingLevelStopsNpcs() throws InterruptedException {
        CountingGhost ghost = new CountingGhost(null, 150);
        level = levelWith(ghost, 1, 1, 1, 1, "####", "#  #", "####");
        level.start();
        Thread.sleep(500L);
        level.stop();
        assertThat(level.isInProgress()).isFalse();
        Thread.sleep(200L);
        int afterStop = ghost.getCalls();
        Thread.sleep(700L);
        assertThat(ghost.getCalls()).isEqualTo(afterStop);
    }
}
