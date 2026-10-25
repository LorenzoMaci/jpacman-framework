package nl.tudelft.jpacman.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.Board;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.board.Square;
import nl.tudelft.jpacman.level.CountingGhost;
import nl.tudelft.jpacman.level.Level;
import nl.tudelft.jpacman.level.LevelFactory;
import nl.tudelft.jpacman.level.MapParser;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.level.PlayerCollisions;
import nl.tudelft.jpacman.level.PlayerFactory;
import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): ciclo di vita della partita e collegamento Game-Level
 * tramite l'observer. Bersaglio: Game.start (r.42 boundary, r.44
 * addObserver, r.45 Level.start), Game.stop (r.59), levelWon (r.97),
 * levelLost (r.102), GameFactory.getPlayerFactory (r.45).
 */
@SuppressWarnings("magicnumber")
class GameLifecycleTest {

    private static final PacManSprites SPRITES = new PacManSprites();

    private MapParser parser;
    private PlayerFactory playerFactory;
    private GameFactory gameFactory;
    private Game game;

    @BeforeEach
    void setUp() {
        parser = new MapParser(new LevelFactory(SPRITES, new GhostFactory(SPRITES)),
            new BoardFactory(SPRITES));
        playerFactory = new PlayerFactory(SPRITES);
        gameFactory = new GameFactory(playerFactory);
    }

    @AfterEach
    void tearDown() {
        if (game != null) {
            game.stop();
        }
    }

    private Game gameOn(String... rows) {
        return gameFactory.createSinglePlayerGame(parser.parseMap(Lists.newArrayList(rows)));
    }

    private Player player() {
        return game.getPlayers().get(0);
    }

    @Test
    void startAndStopDriveTheLevel() {
        game = gameOn("#####", "#P. #", "#####");
        game.start();
        assertThat(game.isInProgress()).isTrue();
        assertThat(game.getLevel().isInProgress()).isTrue();
        game.stop();
        assertThat(game.isInProgress()).isFalse();
        assertThat(game.getLevel().isInProgress()).isFalse();
    }

    @Test
    void winningTheLevelEndsTheGame() {
        game = gameOn("#####", "#P. #", "#####");
        game.start();
        game.move(player(), Direction.EAST);
        assertThat(player().getScore()).isEqualTo(10);
        assertThat(game.isInProgress()).isFalse();
        assertThat(game.getLevel().isInProgress()).isFalse();
    }

    @Test
    void losingTheLevelEndsTheGame() {
        Board board = parser.parseMap(Lists.newArrayList("#######", "#   #.#", "#######"))
            .getBoard();
        CountingGhost ghost = new CountingGhost(null, 100_000);
        ghost.occupy(board.squareAt(2, 1));
        List<Square> starts = Lists.newArrayList(board.squareAt(1, 1));
        Level level = new Level(board, Lists.newArrayList(ghost), starts, new PlayerCollisions());
        game = gameFactory.createSinglePlayerGame(level);

        game.start();
        game.move(player(), Direction.EAST);

        assertThat(player().isAlive()).isFalse();
        assertThat(game.isInProgress()).isFalse();
        assertThat(level.isInProgress()).isFalse();
    }

    @Test
    void gameWithoutPelletsDoesNotStart() {
        game = gameOn("####", "#P #", "####");
        game.start();
        assertThat(game.isInProgress()).isFalse();
        assertThat(game.getLevel().isInProgress()).isFalse();
    }

    @Test
    void gameWithDeadPlayerDoesNotStart() {
        game = gameOn("#####", "#P. #", "#####");
        player().setAlive(false);
        game.start();
        assertThat(game.isInProgress()).isFalse();
    }

    @Test
    void movesAreIgnoredBeforeStart() {
        game = gameOn("#####", "#P. #", "#####");
        Square start = player().getSquare();
        game.move(player(), Direction.EAST);
        assertThat(player().getSquare()).isSameAs(start);
        assertThat(player().getScore()).isZero();
    }

    @Test
    void factoryExposesItsPlayerFactory() {
        assertThat(gameFactory.getPlayerFactory()).isSameAs(playerFactory);
    }
}
