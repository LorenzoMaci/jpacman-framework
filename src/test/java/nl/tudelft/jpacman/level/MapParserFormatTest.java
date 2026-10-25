package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.Lists;
import nl.tudelft.jpacman.PacmanConfigurationException;
import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): validazione del formato delle mappe. Bersaglio:
 * MapParser.parseMap r.166 (checkMapFormat rimosso, TIMED_OUT) e
 * getBoardCreator r.257 (NO_COVERAGE).
 */
class MapParserFormatTest {

    private static final PacManSprites SPRITES = new PacManSprites();
    private BoardFactory boardFactory;
    private MapParser parser;

    @BeforeEach
    void setUp() {
        boardFactory = new BoardFactory(SPRITES);
        parser = new MapParser(new LevelFactory(SPRITES, new GhostFactory(SPRITES)), boardFactory);
    }

    @Test
    void nullTextIsRejected() {
        assertThatThrownBy(() -> parser.parseMap((List<String>) null))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void emptyTextIsRejected() {
        assertThatThrownBy(() -> parser.parseMap(new ArrayList<String>()))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void emptyLinesAreRejected() {
        assertThatThrownBy(() -> parser.parseMap(Lists.newArrayList("", "")))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void linesOfDifferentWidthAreRejected() {
        assertThatThrownBy(() -> parser.parseMap(Lists.newArrayList("###", "#")))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void unknownCharacterIsRejected() {
        assertThatThrownBy(() -> parser.parseMap(Lists.newArrayList("#X#")))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void missingResourceIsRejected() {
        assertThatThrownBy(() -> parser.parseMap("/does-not-exist.txt"))
            .isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void exposesItsBoardFactory() {
        assertThat(parser.getBoardCreator()).isSameAs(boardFactory);
    }
}
