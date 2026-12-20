package com.voidsrift.riftflux.optimization;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Single-consumer cursor for DragonAPI's tick loop. Additions are queued by ParticleEngine until
 * ticking ends. DragonAPI still owns each update, death test and effectiveCount adjustment.
 */
public final class ParticleTickCursor<T> implements Iterator<T> {
    private final ArrayList<T> entries;
    private int size;
    private int read;
    private int write;
    private boolean pending;

    public ParticleTickCursor(ArrayList<T> entries) {
        this.entries = entries;
    }

    public Iterator<T> begin() {
        size = entries.size();
        read = write = 0;
        pending = false;
        return this;
    }

    @Override
    public boolean hasNext() {
        if (read < size) return true;
        finish();
        return false;
    }

    @Override
    public T next() {
        if (read >= size) throw new NoSuchElementException();
        if (entries.size() != size) throw new ConcurrentModificationException();
        keepPending();
        pending = true;
        return entries.get(read++);
    }

    @Override
    public void remove() {
        if (!pending) throw new IllegalStateException();
        pending = false;
    }

    private void keepPending() {
        if (!pending) return;
        if (write != read - 1) entries.set(write, entries.get(read - 1));
        write++;
        pending = false;
    }

    public void finish() {
        if (size == 0) return;
        if (entries.size() != size) throw new ConcurrentModificationException();
        keepPending();
        // An exception during an update leaves all unvisited entries in their original order.
        if (write < read) {
            while (read < size) entries.set(write++, entries.get(read++));
            // The survivors are already in place. A single expiry only needs a tail pop.
            if (size - write == 1) entries.remove(write);
            else entries.subList(write, size).clear();
        }
        size = 0;
    }
}
