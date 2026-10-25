package nl.tudelft.jpacman.sprite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.Graphics;

import org.junit.jupiter.api.Test;

/**
 * TESI (Fase B): avanzamento dei frame delle animazioni. I frame sono
 * sprite finti di larghezza diversa, cosi' getWidth() dice quale frame e'
 * corrente. Con ritardo di 1 ms, dopo 20 ms l'animazione ha avanzato di
 * molti frame. Bersaglio: AnimatedSprite r.92, 116, 121-128, 136-142 ed
 * EmptySprite.split r.20.
 */
@SuppressWarnings("magicnumber")
class AnimatedSpriteTest {

    private static final long WAIT = 20L;

    /** Forza l'aggiornamento dell'animazione: getWidth() da solo non avanza. */
    private static int widthAfterUpdate(AnimatedSprite a) {
        a.draw(mock(Graphics.class), 0, 0, 1, 1);
        return a.getWidth();
    }

    private static Sprite frame(int width) {
        Sprite s = mock(Sprite.class);
        when(s.getWidth()).thenReturn(width);
        when(s.getHeight()).thenReturn(width);
        return s;
    }

    @Test
    void stoppedAnimationStaysOnFirstFrame() throws InterruptedException {
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20), frame(30)},
            1, true, false);
        Thread.sleep(WAIT);
        assertThat(widthAfterUpdate(a)).isEqualTo(10);
    }

    @Test
    void nonLoopingAnimationEndsOnEmptyFrame() throws InterruptedException {
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20)}, 1, false, true);
        Thread.sleep(WAIT);
        assertThat(widthAfterUpdate(a)).isZero();
        assertThat(a.getHeight()).isZero();
    }

    @Test
    void loopingAnimationStaysWithinItsFrames() throws InterruptedException {
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20)}, 1, true, true);
        Thread.sleep(WAIT);
        assertThat(widthAfterUpdate(a)).isIn(10, 20);
    }

    @Test
    void restartMakesAStoppedAnimationRun() throws InterruptedException {
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20)}, 1, false);
        a.restart();
        Thread.sleep(WAIT);
        assertThat(widthAfterUpdate(a)).isZero();
    }

    @Test
    void freezingAnimationKeepsCurrentFrame() throws InterruptedException {
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20)}, 1, false, true);
        a.setAnimating(false);
        Thread.sleep(WAIT);
        assertThat(widthAfterUpdate(a)).isEqualTo(10);
    }

    @Test
    void drawDelegatesToCurrentFrame() {
        Sprite first = frame(10);
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{first, frame(20)}, 100_000, true);
        Graphics g = mock(Graphics.class);
        a.draw(g, 1, 2, 3, 4);
        verify(first).draw(g, 1, 2, 3, 4);
    }

    @Test
    void drawAdvancesAnimationFirst() throws InterruptedException {
        Sprite first = frame(10);
        Sprite second = frame(20);
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{first, second}, 1, false, true);
        Thread.sleep(WAIT);
        Graphics g = mock(Graphics.class);
        a.draw(g, 0, 0, 5, 5);
        verify(first, never()).draw(g, 0, 0, 5, 5);
        verify(second, never()).draw(g, 0, 0, 5, 5);
    }

    @Test
    void splitDelegatesToCurrentFrame() {
        Sprite first = frame(10);
        Sprite part = mock(Sprite.class);
        when(first.split(0, 0, 5, 5)).thenReturn(part);
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{first}, 100_000, true);
        assertThat(a.split(0, 0, 5, 5)).isSameAs(part);
    }

    @Test
    void splitAfterEndIsEmpty() throws InterruptedException {
        Sprite first = frame(10);
        when(first.split(anyInt(), anyInt(), anyInt(), anyInt())).thenReturn(mock(Sprite.class));
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{first}, 1, false, true);
        Thread.sleep(WAIT);
        Sprite split = a.split(0, 0, 5, 5);
        assertThat(split).isInstanceOf(EmptySprite.class);
        assertThat(split.getWidth()).isZero();
    }

    @Test
    void animationEndingExactlyOnLastFrameIsEmpty() throws InterruptedException {
        // Ritardo 100 ms, attesa ~150 ms: due passi, quindi l'indice corrente
        // vale esattamente la lunghezza (bersaglio: currentSprite r.92).
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20)}, 100, false, true);
        Thread.sleep(150L);
        assertThat(widthAfterUpdate(a)).isZero();
    }

    @Test
    void animationKeepsRunningBeforeTheLastFrame() throws InterruptedException {
        // Il numero di passi e' ceil(tempo trascorso / ritardo): dopo ~40 ms
        // un passo (secondo frame), dopo ~140 ms due passi (terzo frame).
        // L'animazione non deve fermarsi prima dell'ultimo frame
        // (bersaglio: update r.142).
        AnimatedSprite a = new AnimatedSprite(new Sprite[]{frame(10), frame(20), frame(30)},
            100, false, true);
        Thread.sleep(40L);
        assertThat(widthAfterUpdate(a)).isEqualTo(20);
        Thread.sleep(100L);
        assertThat(widthAfterUpdate(a)).isEqualTo(30);
    }
}
