package nl.tudelft.jpacman;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.awt.event.KeyEvent;

import nl.tudelft.jpacman.game.Game;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.ui.Action;
import nl.tudelft.jpacman.ui.PacManUiBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * TESI (Fase B): costruzione del gioco senza interfaccia grafica.
 * Bersaglio: Launcher.withMapFile (r.64), makeGame (r.76), makeLevel,
 * moveTowardsDirection (r.160-162), getSinglePlayer (r.168-171).
 */
class LauncherTest {

    @Test
    void makeGameBuildsAndStoresSinglePlayerGame() {
        Launcher launcher = new Launcher();
        Game game = launcher.makeGame();
        assertThat(game).isNotNull();
        assertThat(launcher.getGame()).isSameAs(game);
        assertThat(game.getPlayers()).hasSize(1);
        assertThat(game.getLevel().remainingPellets()).isPositive();
    }

    @Test
    void withMapFileIsFluentAndRemembered() {
        Launcher launcher = new Launcher();
        assertThat(launcher.withMapFile("/board.txt")).isSameAs(launcher);
        assertThat(launcher.getLevelMap()).isEqualTo("/board.txt");
        assertThat(launcher.makeGame()).isNotNull();
    }

    @Test
    void missingMapFileIsAConfigurationError() {
        Launcher launcher = new Launcher().withMapFile("/no-such-map.txt");
        assertThatThrownBy(launcher::makeLevel).isInstanceOf(PacmanConfigurationException.class);
    }

    @Test
    void arrowKeysMoveTheSinglePlayer() {
        Launcher launcher = new Launcher();
        Game game = launcher.makeGame();
        PacManUiBuilder builder = mock(PacManUiBuilder.class, RETURNS_SELF);
        launcher.addSinglePlayerKeys(builder);

        ArgumentCaptor<Action> right = ArgumentCaptor.forClass(Action.class);
        verify(builder).addKey(eq(KeyEvent.VK_RIGHT), right.capture());
        verify(builder).addKey(eq(KeyEvent.VK_LEFT), any(Action.class));
        verify(builder).addKey(eq(KeyEvent.VK_UP), any(Action.class));
        verify(builder).addKey(eq(KeyEvent.VK_DOWN), any(Action.class));

        Player player = game.getPlayers().get(0);
        game.start();
        right.getValue().doAction();
        game.stop();
        assertThat(player.getScore()).isEqualTo(10);
        assertThat(player.getDirection()).isEqualTo(nl.tudelft.jpacman.board.Direction.EAST);
    }
}
