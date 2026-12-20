package com.voidsrift.riftflux.optimization;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * Indexed particle layer. Live entries occupy [head, split) and [split + gap, end).
 * The gap follows the update loop, so sequential removals move each survivor at most once.
 * Appends are immediately visible, including particles spawned during another particle's tick.
 */
public final class ParticleLayer<E> extends AbstractList<E> implements RandomAccess {
    private Object[] data = new Object[16];
    private int head, split, gap, end;
    private RenderIterator renderIterator;

    /** DragonAPI's render pass is read-only. Keep normal List iterators for all other users. */
    public Iterator<E> renderIterator() {
        if (renderIterator == null) renderIterator = new RenderIterator();
        if (renderIterator.inUse) return new RenderIterator().begin();
        return renderIterator.begin();
    }

    private final class RenderIterator implements Iterator<E> {
        private int index, limit, version;
        private boolean contiguous;
        private boolean inUse;

        private Iterator<E> begin() {
            index = 0;
            limit = size();
            version = modCount;
            contiguous = gap == 0;
            inUse = true;
            return this;
        }

        @Override public boolean hasNext() {
            if (index < limit) return true;
            inUse = false;
            return false;
        }

        @SuppressWarnings("unchecked")
        @Override public E next() {
            if (index >= limit) throw new NoSuchElementException();
            int i = index++;
            // Contiguous layers can skip gap arithmetic. A render callback can clear or edit
            // a layer. DragonAPI ignores missing entries and starts new effects next pass.
            if (contiguous && modCount == version) return (E) data[head + i];
            return i < size() ? get(i) : null;
        }
    }

    @Override public int size() {
        return end - head - gap;
    }

    private int physical(int index) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException();
        int offset = head + index;
        return offset < split ? offset : offset + gap;
    }

    @SuppressWarnings("unchecked")
    @Override public E get(int index) {
        return (E) data[physical(index)];
    }

    @SuppressWarnings("unchecked")
    @Override public E set(int index, E element) {
        int offset = physical(index);
        E previous = (E) data[offset];
        data[offset] = element;
        return previous;
    }

    @Override public boolean add(E element) {
        if (end == data.length) {
            compact();
            // Keep slack even at a power-of-two cap, where each append follows one eviction.
            if (end >= data.length - (data.length >>> 2)) data = Arrays.copyOf(data, data.length * 2);
        }
        data[end++] = element;
        modCount++;
        return true;
    }

    @Override public void add(int index, E element) {
        int count = size();
        if (index == count) {
            add(element);
            return;
        }
        if (index < 0 || index > count) throw new IndexOutOfBoundsException();
        compact();
        add(element);
        System.arraycopy(data, index, data, index + 1, count - index);
        data[index] = element;
    }

    @Override public E remove(int index) {
        E previous = get(index);
        modCount++;
        if (index == 0) {
            // Capacity eviction. Consume a gap that precedes the first live entry.
            if (head == split) {
                head += gap;
                gap = 0;
            }
            data[head++] = null;
            if (head > split) split = head;
        } else {
            int next = head + index;
            if (gap != 0 && next != split) {
                if (next == split + 1) {
                    // One survivor between expired particles. Move only that reference.
                    data[split] = data[split + gap];
                    data[split + gap] = null;
                } else if (next > split) {
                    System.arraycopy(data, split + gap, data, split, next - split);
                    Arrays.fill(data, Math.max(next, split + gap), next + gap, null);
                } else {
                    System.arraycopy(data, next, data, next + gap, split - next);
                    Arrays.fill(data, next, Math.min(split, next + gap), null);
                }
            }
            split = next;
            data[split + gap++] = null;
        }
        if (size() == 0) head = split = gap = end = 0;
        return previous;
    }

    /** Restore contiguous iteration without forcing the first live element back to slot zero. */
    public void finishTick() {
        if (gap == 0) return;
        int prefix = split - head;
        int suffix = end - split - gap;
        // Move the shorter run. Only the vacated live slots need clearing, even for a large gap.
        if (prefix < suffix) {
            System.arraycopy(data, head, data, head + gap, prefix);
            Arrays.fill(data, head, head + Math.min(prefix, gap), null);
            head += gap;
        } else {
            System.arraycopy(data, split + gap, data, split, suffix);
            Arrays.fill(data, end - Math.min(suffix, gap), end, null);
            end -= gap;
        }
        split = head;
        gap = 0;
    }

    public void compact() {
        if (head == 0 && gap == 0) return;
        int count = size();
        if (head != 0) System.arraycopy(data, head, data, 0, split - head);
        System.arraycopy(data, split + gap, data, split - head, end - split - gap);
        Arrays.fill(data, count, end, null);
        head = split = gap = 0;
        end = count;
    }

    @Override public void clear() {
        Arrays.fill(data, head, end, null);
        head = split = gap = end = 0;
        modCount++;
    }
}
