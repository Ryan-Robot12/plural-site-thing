package managers;

import java.util.*;

import core.Alter;
import data.FrontEntry;
import data.TimeButComparable;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;

/**
 * Class for managing front history
 */
public class FrontHistoryManager {
	/**
	 * Map of alters to a list of their front entries
	 */
	private Map<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> frontHistory;
	
	/**
	 * Constructs a new front history manager with a blank map of entries
	 */
	public FrontHistoryManager() {
		this(new HashMap<Alter, List<FrontEntry>>());
	}
	
	/**
	 * Constructs a new front history manager with an initial map of entries
	 * @param initialEntries initial map of alter:list of front entries
	 */
	public FrontHistoryManager(Map<Alter, List<FrontEntry>> initialEntries) {
		this.frontHistory = initialEntries;
	}

	/**
	 * Adds an entry to the given alter's history
	 * @param entry entry to add
	 */
	public void addEntry(FrontEntry entry) {
		List<FrontEntry> alterEntries = frontHistory.get(entry.alter);
		if (alterEntries == null) {
			alterEntries = new ArrayList<FrontEntry>();
			frontHistory.put(entry.alter, alterEntries);
			alterEntries = frontHistory.get(entry.alter);
		}
		alterEntries.addLast(entry);
	}
	
	/**
	 * Gets and returns all front history entries
	 * @return a Map of alter:list of front entries
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistory() {
		return frontHistory;
	}

	/**
	 * Gets the front history for a specific alter
	 * @param alter alter to get history for
	 * @return List<FrontEntry> if the alter is in the map, otherwise null
	 */
	public List<FrontEntry> getFrontHistory(Alter alter) {
		List<FrontEntry> entries = frontHistory.get(alter);
		return entries == null ? new ArrayList<FrontEntry>() : entries.reversed();
	}
}
