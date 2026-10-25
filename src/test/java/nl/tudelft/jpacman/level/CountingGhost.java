package nl.tudelft.jpacman.level;

import java.util.EnumMap;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.npc.Ghost;

/**
 * TESI (Fase B): fantasma di test deterministico. Decide sempre la stessa
 * direzione e conta quante volte il livello gli chiede una mossa, cosi' i
 * test possono osservare lo scheduling degli NPC in {@link Level}.
 */
public class CountingGhost extends Ghost {

    private final AtomicInteger calls = new AtomicInteger();
    private final Direction direction;

    /**
     * @param direction mossa restituita a ogni richiesta (null = nessuna).
     * @param interval  intervallo tra due mosse, in millisecondi.
     */
    public CountingGhost(Direction direction, int interval) {
        super(new EnumMap<>(Direction.class), interval, 1);
        this.direction = direction;
    }

    @Override
    public Optional<Direction> nextAiMove() {
        calls.incrementAndGet();
        return Optional.ofNullable(direction);
    }

    public int getCalls() {
        return calls.get();
    }
}
