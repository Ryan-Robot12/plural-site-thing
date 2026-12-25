package managers;

import java.time.LocalDateTime;
import java.util.*;
import java.util.Map.Entry;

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
	private Map<Alter, List<FrontEntry>> frontHistory;
	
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
	 * @return List[FrontEntry] sorted from latest -> oldest if the alter is in the map, otherwise null
	 */
	public List<FrontEntry> getFrontHistory(Alter alter) {
		List<FrontEntry> entries = frontHistory.get(alter);
//		System.out.println("alter: " + alter + " numEntries=" + entries.size());
		return entries == null ? new ArrayList<FrontEntry>() : entries.reversed();
	}
	
	/**
	 * Finds the first entry in an alter's front history where the **start** timestamp is **after** a given timestamp
	 * @param entries the list of entries to look through
	 * @param timestamp timestamp to look for
	 * @return -2 if error (no entries in map, given list=null, given list=empty), -1 if no matching entries, otherwise list index
	 */
	private int lookUpAfter(List<FrontEntry> entries, LocalDateTime timestamp) {
		if (frontHistory.isEmpty() || entries == null || entries.isEmpty()) {
			return -2;
		}
		int low = 0;
	    int high = entries.size() - 1;
	    int resultIndex = -1;

	    while (low <= high) {
	        int mid = low + (high - low) / 2;
	        LocalDateTime current = entries.get(mid).start;

	        if (!current.isBefore(timestamp)) {
	            resultIndex = mid;
	            low = mid + 1;
	        } else {
	            high = mid - 1;
	        }
	    }
	    return resultIndex;
	}
	
	/**
	 * Finds the last entry in an alter's list where the **start** timestamp is **before** the given timestamp
	 * @param entries the list of entries to look through
	 * @param timestamp timestamp to compare entries against
	 * @return -2 if error (no entries in map, given list=null, given list=empty), -1 if no matching entries, otherwise list index
	 */
	private int lookUpBefore(List<FrontEntry> entries, LocalDateTime timestamp) {
		if (frontHistory.isEmpty() || entries == null || entries.isEmpty()) {
			return -2;
		}
		int low = 0;
	    int high = entries.size() - 1;
	    int resultIndex = -1;

	    while (low <= high) {
	        int mid = low + (high - low) / 2;
	        LocalDateTime current = entries.get(mid).start;
//	        System.out.println("" + current + " - " + timestamp);
//	        System.out.println(!current.isAfter(timestamp));

	        if (!current.isAfter(timestamp)) {
	            resultIndex = mid;
	            high = mid - 1;
	        } else {
	            low = mid + 1;
	        }
	    }
	    return resultIndex;
	}
	
	/**
	 * Gets all entries for the given alter that are *before* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 */
	public List<FrontEntry> getFrontHistoryBefore(Alter alter, LocalDateTime before) {
		return beforeSearchHelper(getFrontHistory(alter), before);
	}
	
	/**
	 * Helper method to make sure getFrontHistoryBefore and getAllFrontHistoryBefore don't have to do extra work :)
	 * @param entries List of front entries to search through
	 * @param before the latest a matching entry's **start** can be
	 * @return list of matching elements
	 */
	private List<FrontEntry> beforeSearchHelper(List<FrontEntry> entries, LocalDateTime before) {
		int idOfLastEntryBeforeDate = lookUpBefore(entries, before);
//		System.out.println("id: " + idOfLastEntryBeforeDate);
		if (idOfLastEntryBeforeDate < 0) {
			return new ArrayList<FrontEntry>();
		}
		return entries.subList(idOfLastEntryBeforeDate, entries.size());
	}

	/**
	 * Gets all entries for the given alter that are *after* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 */
	public List<FrontEntry> getFrontHistoryAfter(Alter alter, LocalDateTime after) {
		return afterSearchHelper(getFrontHistory(alter), after);
	}

	
	/**
	 * Helper method to make sure getFrontHistoryAfter and getAllFrontHistoryAfter don't have to do extra work :)
	 * @param entries List of front entries to search through
	 * @param before the earliest a matching entry's **start** can be
	 * @return list of matching elements
	 */
	private List<FrontEntry> afterSearchHelper(List<FrontEntry> entries, LocalDateTime after) {
		int idOfFirstEntryAfterDate = lookUpAfter(entries, after);
		if (idOfFirstEntryAfterDate < 0) {
			return new ArrayList<FrontEntry>();
		}
		// can safely increment here because subList is [a, b)
		return entries.subList(0, idOfFirstEntryAfterDate + 1);
	}
	
	/**
	 * Gets and returns a Map of all alters' entries where the *start* timestamp is *before* the given timestamp.
	 * 
	 * Alters that have no matching entries will not be included in the returned map!
	 * @param before timestamp to match against
	 * @return Map[Alter, List[FrontEntry]] where each List is sorted in descending (most recent -> oldest) order
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistoryBefore(LocalDateTime before) {
		Map<Alter, List<FrontEntry>> allEntries = new HashMap<Alter, List<FrontEntry>>();
		if (frontHistory.isEmpty()) {
			return allEntries;
		}
		for (Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
//			System.out.println("searching: " + alter);
			List<FrontEntry> entriesBefore = beforeSearchHelper(entry.getValue().reversed(), before);
//			System.out.println("numMatching: " + entriesBefore.size());
			if (!entriesBefore.isEmpty()) {
				allEntries.put(alter, entriesBefore);
			}
		}
		return allEntries;
	}

	/**
	 * Gets and returns a Map of all alters' entries where the *start* timestamp is *after* the given timestamp.
	 * 
	 * Alters that have no matching entries will not be included in the returned map!
	 * @param after timestamp to match against
	 * @return Map[Alter, List[FrontEntry]] where each List is sorted in descending (most recent -> oldest) order
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistoryAfter(LocalDateTime after) {
		Map<Alter, List<FrontEntry>> allEntries = new HashMap<Alter, List<FrontEntry>>();
		if (frontHistory.isEmpty()) {
			return allEntries;
		}
		for (Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
			List<FrontEntry> entriesAfter = afterSearchHelper(entry.getValue().reversed(), after);
			if (!entriesAfter.isEmpty()) {
				allEntries.put(alter, entriesAfter);
			}
		}
		return allEntries;
	}
}
