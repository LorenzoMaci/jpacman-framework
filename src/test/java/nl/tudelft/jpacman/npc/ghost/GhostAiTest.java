package nl.tudelft.jpacman.npc.ghost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.Board;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.level.LevelFactory;
import nl.tudelft.jpacman.level.MapParser;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.level.PlayerFactory;
import nl.tudelft.jpacman.npc.Ghost;
import nl.tudelft.jpacman.sprite.PacManSprites;
import nl.tudelft.jpacman.sprite.Sprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B, suite arricchita): asserzioni sul comportamento dell'IA
 * dei fantasmi. Bersaglio: i mutanti sopravvissuti della baseline su
 * Blinky.nextAiMove (r.88, 95, 96), Pinky (r.102), Clyde (r.98-110),
 * Inky (r.90-122) e Ghost (nextMove r.45, getSprite r.71, getInterval
 * r.80, randomMove r.93-101). Ogni test usa una mappa minima e
 * deterministica: un corridoio orizzontale chiuso da muri.
 */
@SuppressWarnings({"magicnumber", "PMD.TooManyMethods"})
class GhostAiTest {

    private static final PacManSprites SPRITES = new PacManSprites();

    /** Corridoio con caselle libere x = 1..12 sulla riga y = 1. */
    private static final String[] CORRIDOR_12 = {
        "##############",
        "#            #",
        "##############"
    };

    /** Corridoio con caselle libere x = 1..14 sulla riga y = 1. */
    private static final String[] CORRIDOR_14 = {
        "################",
        "#              #",
        "################"
    };

    private MapParser parser;
    private PlayerFactory playerFactory;
    private GhostFactory ghostFactory;

    @BeforeEach
    void setUp() {
        ghostFactory = new GhostFactory(SPRITES);
        parser = new MapParser(new LevelFactory(SPRITES, ghostFactory),
            new BoardFactory(SPRITES));
        playerFactory = new PlayerFactory(SPRITES);
    }

    private Board board(String... rows) {
        return parser.parseMap(Lists.newArrayList(rows)).getBoard();
    }

    private Player playerAt(Board board, int x, int y) {
        Player player = playerFactory.createPacMan();
        player.occupy(board.squareAt(x, y));
        return player;
    }

    private static <G extends Ghost> G place(G ghost, Board board, int x, int y) {
        ghost.occupy(board.squareAt(x, y));
        return ghost;
    }

    // ------------------------------------------------------------ Blinky

    @Test
    void blinkyChasesPlayerEastward() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 5, 1);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        assertThat(blinky.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void blinkyChasesPlayerWestward() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 3, 1);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 8, 1);
        assertThat(blinky.nextAiMove()).contains(Direction.WEST);
    }

    @Test
    void blinkyWithoutPlayerHasNoAiMove() {
        Board b = board(CORRIDOR_12);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        assertThat(blinky.nextAiMove()).isEmpty();
    }

    @Test
    void blinkyCannotReachWalledOffPlayer() {
        Board b = board("#####", "# # #", "#####");
        playerAt(b, 3, 1);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        assertThat(blinky.nextAiMove()).isEmpty();
    }

    // ------------------------------------------------------------- Pinky

    @Test
    void pinkyAmbushesFourSquaresAheadOfPlayer() {
        // Giocatore in x=2 rivolto a EST: Pinky punta a x=6. Partendo da
        // x=4 deve andare a EST, cioe' lontano dal giocatore (un
        // inseguitore come Blinky andrebbe invece a OVEST).
        Board b = board(CORRIDOR_12);
        playerAt(b, 2, 1);
        Ghost pinky = place(ghostFactory.createPinky(), b, 4, 1);
        assertThat(pinky.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void pinkyFollowsPlayerDirection() {
        Board b = board(CORRIDOR_12);
        Player player = playerAt(b, 8, 1);
        player.setDirection(Direction.WEST);
        Ghost pinky = place(ghostFactory.createPinky(), b, 6, 1);
        assertThat(pinky.nextAiMove()).contains(Direction.WEST);
    }

    @Test
    void pinkyApproachesTargetFromBeyond() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 2, 1);
        Ghost pinky = place(ghostFactory.createPinky(), b, 10, 1);
        assertThat(pinky.nextAiMove()).contains(Direction.WEST);
    }

    @Test
    void pinkyAlreadyOnTargetHasNoAiMove() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 2, 1);
        Ghost pinky = place(ghostFactory.createPinky(), b, 6, 1);
        assertThat(pinky.nextAiMove()).isEmpty();
    }

    @Test
    void pinkyWithoutPlayerHasNoAiMove() {
        Board b = board(CORRIDOR_12);
        Ghost pinky = place(ghostFactory.createPinky(), b, 6, 1);
        assertThat(pinky.nextAiMove()).isEmpty();
    }

    // ------------------------------------------------------------- Clyde

    @Test
    void clydeChasesPlayerWhenFarAway() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 12, 1);
        Ghost clyde = place(ghostFactory.createClyde(), b, 1, 1);
        assertThat(clyde.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void clydeChasesPlayerAtNineSquares() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 10, 1);
        Ghost clyde = place(ghostFactory.createClyde(), b, 1, 1);
        assertThat(clyde.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void clydeFleesAtExactlyEightSquares() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 10, 1);
        Ghost clyde = place(ghostFactory.createClyde(), b, 2, 1);
        assertThat(clyde.nextAiMove()).contains(Direction.WEST);
    }

    @Test
    void clydeFleesWhenPlayerIsClose() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 8, 1);
        Ghost clyde = place(ghostFactory.createClyde(), b, 10, 1);
        assertThat(clyde.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void clydeWithoutPlayerHasNoAiMove() {
        Board b = board(CORRIDOR_12);
        Ghost clyde = place(ghostFactory.createClyde(), b, 1, 1);
        assertThat(clyde.nextAiMove()).isEmpty();
    }

    @Test
    void clydeCannotReachWalledOffPlayer() {
        Board b = board("#####", "# # #", "#####");
        playerAt(b, 3, 1);
        Ghost clyde = place(ghostFactory.createClyde(), b, 1, 1);
        assertThat(clyde.nextAiMove()).isEmpty();
    }

    // -------------------------------------------------------------- Inky

    /**
     * Blinky in x=1, giocatore in x=3 rivolto a EST: il punto a due
     * caselle dal giocatore e' x=5, il vettore Blinky->x=5 vale 4, quindi
     * Inky punta a x=9.
     */
    private Board inkyScenario() {
        Board b = board(CORRIDOR_14);
        place(ghostFactory.createBlinky(), b, 1, 1);
        playerAt(b, 3, 1);
        return b;
    }

    @Test
    void inkyMovesTowardsPointMirroredFromBlinky() {
        Board b = inkyScenario();
        Ghost inky = place(ghostFactory.createInky(), b, 7, 1);
        assertThat(inky.nextAiMove()).contains(Direction.EAST);
    }

    @Test
    void inkyApproachesTargetFromBeyond() {
        Board b = inkyScenario();
        Ghost inky = place(ghostFactory.createInky(), b, 12, 1);
        assertThat(inky.nextAiMove()).contains(Direction.WEST);
    }

    @Test
    void inkyOnTargetHasNoAiMove() {
        Board b = inkyScenario();
        Ghost inky = place(ghostFactory.createInky(), b, 9, 1);
        assertThat(inky.nextAiMove()).isEmpty();
    }

    @Test
    void inkyWithoutBlinkyHasNoAiMove() {
        Board b = board(CORRIDOR_14);
        playerAt(b, 3, 1);
        Ghost inky = place(ghostFactory.createInky(), b, 7, 1);
        assertThat(inky.nextAiMove()).isEmpty();
    }

    @Test
    void inkyWithoutPlayerHasNoAiMove() {
        Board b = board(CORRIDOR_14);
        place(ghostFactory.createBlinky(), b, 1, 1);
        Ghost inky = place(ghostFactory.createInky(), b, 7, 1);
        assertThat(inky.nextAiMove()).isEmpty();
    }

    // ------------------------------------------- Ghost (comportamento base)

    @Test
    void randomMoveTakesTheOnlyFreeDirection() {
        // Nessun giocatore: l'IA non decide e nextMove ricade su
        // randomMove, che in un vicolo cieco ha una sola scelta.
        Board b = board("####", "#  #", "####");
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        assertThat(blinky.nextMove()).isEqualTo(Direction.EAST);
    }

    @Test
    void randomMoveInClosedCellIsNull() {
        Board b = board("###", "# #", "###");
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        assertThat(blinky.nextMove()).isNull();
    }

    @Test
    void nextMoveUsesAiDecisionWhenAvailable() {
        Board b = board(CORRIDOR_12);
        playerAt(b, 1, 1);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 6, 1);
        assertThat(blinky.nextMove()).isEqualTo(Direction.WEST);
    }

    @Test
    void ghostSpriteFollowsDirection() {
        Map<Direction, Sprite> sprites = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            sprites.put(d, mock(Sprite.class));
        }
        Ghost blinky = new Blinky(sprites);
        assertThat(blinky.getDirection()).isEqualTo(Direction.EAST);
        assertThat(blinky.getSprite()).isSameAs(sprites.get(Direction.EAST));
        blinky.setDirection(Direction.SOUTH);
        assertThat(blinky.getDirection()).isEqualTo(Direction.SOUTH);
        assertThat(blinky.getSprite()).isSameAs(sprites.get(Direction.SOUTH));
    }

    @RepeatedTest(10)
    void moveIntervalsStayInDeclaredRange() {
        assertThat(ghostFactory.createBlinky().getInterval()).isBetween(250L, 299L);
        assertThat(ghostFactory.createPinky().getInterval()).isBetween(200L, 249L);
        assertThat(ghostFactory.createInky().getInterval()).isBetween(250L, 299L);
        assertThat(ghostFactory.createClyde().getInterval()).isBetween(250L, 299L);
    }

    @Test
    void aiMoveIsOptionalNotNull() {
        Board b = board(CORRIDOR_12);
        Ghost blinky = place(ghostFactory.createBlinky(), b, 1, 1);
        Optional<Direction> move = blinky.nextAiMove();
        assertThat(move).isNotNull();
    }
}
