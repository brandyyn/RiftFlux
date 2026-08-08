package invmod.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import it.unimi.dsi.fastutil.ints.IntArrayList;

public class FiniteSelectionPool<T> implements ISelect<T> {
	private List<ISelect<T>> selections;
	private IntArrayList currentAmounts;
	private IntArrayList originalAmounts;
	private int totalAmount;
	private int originalAmount;
	private Random rand;

	public FiniteSelectionPool() {
		this.selections = new ArrayList<ISelect<T>>();
		this.currentAmounts = new IntArrayList();
		this.originalAmounts = new IntArrayList();
		this.totalAmount = 0;
		this.rand = new Random();
	}

	public void addEntry(T entry, int amount) {
		SingleSelection selection = new SingleSelection(entry);
		addEntry(selection, amount);
	}

	public void addEntry(ISelect<T> entry, int amount) {
		this.selections.add(entry);
		this.currentAmounts.add(amount);
		this.originalAmounts.add(amount);
		this.originalAmount = (this.totalAmount += amount);
	}

	public T selectNext() {
		if (this.totalAmount < 1) {
			regeneratePool();
		}
		float r = this.rand.nextInt(this.totalAmount);
		for (int i = 0; i < this.selections.size(); i++) {
			int amountLeft = this.currentAmounts.getInt(i);
			if (r < amountLeft) {
				this.currentAmounts.set(i, amountLeft - 1);
				this.totalAmount -= 1;
				return this.selections.get(i).selectNext();
			}

			r -= amountLeft;
		}

		return null;
	}

	public FiniteSelectionPool<T> clone() {
		FiniteSelectionPool clone = new FiniteSelectionPool();
		for (int i = 0; i < this.selections.size(); i++) {
			clone.addEntry(this.selections.get(i), this.originalAmounts.getInt(i));
		}

		return clone;
	}

	public void reset() {
		regeneratePool();
	}

	public String toString() {
		String s = "FiniteSelectionPool@" + Integer.toHexString(hashCode()) + "#Size=" + this.selections.size();
		for (int i = 0; i < this.selections.size(); i++) {
			s = s + "\n\tEntry " + i + "   Amount: " + this.originalAmounts.getInt(i);
			s = s + "\n\t" + this.selections.get(i).toString();
		}
		return s;
	}

	private void regeneratePool() {
		this.totalAmount = this.originalAmount;
		for (int i = 0; i < this.selections.size(); i++) {
			this.currentAmounts.set(i, this.originalAmounts.getInt(i));
		}
	}
}
