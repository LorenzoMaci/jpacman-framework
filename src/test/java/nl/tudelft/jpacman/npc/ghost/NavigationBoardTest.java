package nl.tudelft.jpacman.npc.ghost;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.board.Board;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.level.LevelFactory;
import nl.tudelft.jpacman.level.MapParser;
import nl.tudelft.jpacman.level.Pellet;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): ricerca di un'unita' sull'intera board.
 * Bersaglio: Navigation.findUnitInBoard r.122-126 (NO_COVERAGE).
 */
class NavigationBoardTest {

    private static final PacManSprites SPRITES = new PacManSprites();
    private MapParser parser;

    @BeforeEach
    void setUp() {
        parser = new MapParser(new LevelFactory(SPRITES, new GhostFactory(SPRITES)),
            new BoardFactory(SPRITES));
    }

    private Board board(String... rows) {
        return parser.parseMap(Lists.newArrayList(rows)).getBoard();
    }

    @Test
    void findsUnitInTheLastSquare() {
        Board b = board("   ", "  .");
        Pellet found = Navigation.findUnitInBoard(Pellet.class, b);
        assertThat(found).isNotNull();
        assertThat(found.getSquare()).isSameAs(b.squareAt(2, 1));
    }

    @Test
    void scansRowByRow() {
        Board b = board("  .", ".  ");
        Pellet found = Navigation.findUnitInBoard(Pellet.class, b);
        assertThat(found.getSquare()).isSameAs(b.squareAt(2, 0));
    }

    @Test
    void returnsNullWhenAbsent() {
        Board b = board("   ", "   ");
        assertThat(Navigation.findUnitInBoard(Pellet.class, b)).isNull();
    }
}
