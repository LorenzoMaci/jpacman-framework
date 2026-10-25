package nl.tudelft.jpacman.board;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import nl.tudelft.jpacman.sprite.PacManSprites;
import nl.tudelft.jpacman.sprite.Sprite;
import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): confini della board, invarianti e movimento delle unita'.
 * Bersaglio: Board.withinBorders (r.92, 9 mutanti NO_COVERAGE),
 * Board/Square/Unit.invariant (eseguiti solo dagli assert), Unit.occupy
 * (r.77), Unit.squaresAheadOf (r.123, 127), Unit.getDirection (r.42),
 * BoardFactory Ground/Wall.getSprite (r.107, 140).
 */
@SuppressWarnings("magicnumber")
class BoardInvariantTest {

    private static Square[][] grid(int width, int height) {
        Square[][] grid = new Square[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new BasicSquare();
            }
        }
        return grid;
    }

    @Test
    void cornersAreWithinBorders() {
        Board board = new Board(grid(2, 3));
        assertThat(board.withinBorders(0, 0)).isTrue();
        assertThat(board.withinBorders(1, 2)).isTrue();
    }

    @Test
    void outsideIsNotWithinBorders() {
        Board board = new Board(grid(2, 3));
        assertThat(board.withinBorders(2, 0)).isFalse();
        assertThat(board.withinBorders(-1, 0)).isFalse();
        assertThat(board.withinBorders(0, 3)).isFalse();
        assertThat(board.withinBorders(0, -1)).isFalse();
    }

    @Test
    void boardInvariantDetectsMissingSquare() {
        Square[][] grid = grid(2, 2);
        Board board = new Board(grid);
        assertThat(board.invariant()).isTrue();
        grid[1][1] = null;
        assertThat(board.invariant()).isFalse();
    }

    @Test
    void squareInvariantDetectsForeignOccupant() {
        Square home = new BasicSquare();
        Square other = new BasicSquare();
        Unit unit = new BasicUnit();
        unit.occupy(home);
        assertThat(home.invariant()).isTrue();
        other.put(unit);
        assertThat(other.invariant()).isFalse();
    }

    @Test
    void unitInvariantDetectsInconsistentSquare() {
        Square square = new BasicSquare();
        Unit unit = new BasicUnit();
        assertThat(unit.invariant()).isTrue();
        unit.occupy(square);
        assertThat(unit.invariant()).isTrue();
        square.remove(unit);
        assertThat(unit.invariant()).isFalse();
    }

    @Test
    void occupyingNewSquareLeavesTheOldOne() {
        Square first = new BasicSquare();
        Square second = new BasicSquare();
        Unit unit = new BasicUnit();
        unit.occupy(first);
        unit.occupy(second);
        assertThat(first.getOccupants()).doesNotContain(unit);
        assertThat(second.getOccupants()).containsExactly(unit);
    }

    @Test
    void leavingSquareEmptiesIt() {
        Square square = new BasicSquare();
        Unit unit = new BasicUnit();
        unit.occupy(square);
        unit.leaveSquare();
        assertThat(unit.hasSquare()).isFalse();
        assertThat(square.getOccupants()).isEmpty();
    }

    @Test
    void squaresAheadFollowTheDirection() {
        Square[][] grid = grid(4, 1);
        new BoardFactory(mock(PacManSprites.class)).createBoard(grid);
        Unit unit = new BasicUnit();
        unit.occupy(grid[0][0]);

        assertThat(unit.getDirection()).isEqualTo(Direction.EAST);
        assertThat(unit.squaresAheadOf(0)).isSameAs(grid[0][0]);
        assertThat(unit.squaresAheadOf(2)).isSameAs(grid[2][0]);

        unit.setDirection(Direction.WEST);
        assertThat(unit.getDirection()).isEqualTo(Direction.WEST);
        assertThat(unit.squaresAheadOf(1)).isSameAs(grid[3][0]);
    }

    @Test
    void groundAndWallUseTheirSprites() {
        PacManSprites sprites = mock(PacManSprites.class);
        Sprite ground = mock(Sprite.class);
        Sprite wall = mock(Sprite.class);
        when(sprites.getGroundSprite()).thenReturn(ground);
        when(sprites.getWallSprite()).thenReturn(wall);
        BoardFactory factory = new BoardFactory(sprites);

        Square g = factory.createGround();
        Square w = factory.createWall();
        assertThat(g.getSprite()).isSameAs(ground);
        assertThat(w.getSprite()).isSameAs(wall);
        assertThat(g.isAccessibleTo(new BasicUnit())).isTrue();
        assertThat(w.isAccessibleTo(new BasicUnit())).isFalse();
    }
}
