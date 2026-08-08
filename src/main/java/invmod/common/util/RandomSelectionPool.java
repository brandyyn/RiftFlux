package invmod.common.util;

import invmod.common.mod_Invasion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import it.unimi.dsi.fastutil.floats.FloatArrayList;

public class RandomSelectionPool<EntityIMLiving> implements ISelect<EntityIMLiving> 
{
	private List<ISelect<EntityIMLiving>> selections;
	private FloatArrayList weights;
	private float totalWeight;
	private Random rand;

	public RandomSelectionPool() 
	{
		this.selections = new ArrayList<ISelect<EntityIMLiving>>();
		this.weights = new FloatArrayList();
		this.totalWeight = 0.0F;
		this.rand = new Random();
	}

	public void addEntry(EntityIMLiving entry, float weight) 
	{
		SingleSelection selection = new SingleSelection(entry);
		addEntry(selection, weight);
	}

	public void addEntry(ISelect<EntityIMLiving> entry, float weight) 
	{
		this.selections.add(entry);
		this.weights.add(weight);
		this.totalWeight += weight;
	}

	public EntityIMLiving selectNext() 
	{
		float r = this.rand.nextFloat() * this.totalWeight;
		for (int i = 0; i < this.selections.size(); i++)
		{
			float weight = this.weights.getFloat(i);
			if (r < weight)
			{
				return this.selections.get(i).selectNext();
			}

			r -= weight;
		}

		if (this.selections.size() > 0)
		{
			mod_Invasion.log("RandomSelectionPool invalid setup or rounding error. Failing safe.");
			return this.selections.get(0).selectNext();
		}
		return null;
	}

	public RandomSelectionPool<EntityIMLiving> clone() 
	{
		RandomSelectionPool clone = new RandomSelectionPool();
		for (int i = 0; i < this.selections.size(); i++)
		{
			clone.addEntry(this.selections.get(i), this.weights.getFloat(i));
		}

		return clone;
	}

	public void reset() {
	}

	public String toString() 
	{
		String s = "RandomSelectionPool@" + Integer.toHexString(hashCode()) + "#Size=" + this.selections.size();
		for (int i = 0; i < this.selections.size(); i++)
		{
			s = s + "\n\tEntry " + i + "   Weight: " + this.weights.getFloat(i);
			s = s + "\n\t" + this.selections.get(i).toString();
		}
		return s;
	}
}
