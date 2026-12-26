package managers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import core.Alter;
import data.FrontEntry;
import data.TimeButComparable;
import edu.ncsu.csc316.dsa.Position;
import edu.ncsu.csc316.dsa.map.Map.Entry;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;
import edu.ncsu.csc316.dsa.map.search_tree.RedBlackTreeMap;

/**
 * Class for managing front history. Goals
 * view front history (done, easy)
 * edit front history entries 
 * delete front history entries
 * search (by alter, front type, date/time, note content)
 */
public class FrontHistoryManager {
	// NOTE: Entry<K, V> is from the DataStructures.jar file
	// while Map.Entry<K, V> is from java.util
	// I hate it too, but I don't trust my hash maps enough c:
	/**
	 * Map of alters to a list of their front entries
	 */
	private Map<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> frontHistory;
	
	/**
	 * Constructs a new front history manager with a blank map of entries
	 */
	public FrontHistoryManager() {
		this(new HashMap<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>>());
	}
	
	/**
	 * Constructs a new front history manager with an initial map of entries
	 * @param initialEntries initial map of alter:list of front entries
	 */
	public FrontHistoryManager(Map<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> initialEntries) {
		this.frontHistory = initialEntries;
	}

	/**
	 * Adds an entry to the given alter's history
	 * @param entry entry to add
	 */
	public void addEntry(FrontEntry entry) {
		BinarySearchTreeMap<TimeButComparable, FrontEntry> alterEntries = frontHistory.get(entry.alter);
		if (alterEntries == null) {
			alterEntries = new RedBlackTreeMap<TimeButComparable, FrontEntry>();
			frontHistory.put(entry.alter, alterEntries);
			alterEntries = frontHistory.get(entry.alter);
		}
		alterEntries.put(new TimeButComparable(entry.start), entry);
	}
	
	/**
	 * Gets and returns all front history entries
	 * @return a Map of alter:list of front entries
	 */
	public Map<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> getAllFrontHistory() {
		return frontHistory;
	}

	/**
	 * Gets the front history for a specific alter
	 * @param alter alter to get history for
	 * @return List[FrontEntry] sorted from latest -> oldest if the alter is in the map, otherwise null
	 */
	public BinarySearchTreeMap<TimeButComparable, FrontEntry> getFrontHistory(Alter alter) {
		BinarySearchTreeMap<TimeButComparable, FrontEntry> entries = frontHistory.get(alter);
//		System.out.println("alter: " + alter + " numEntries=" + entries.size());
		return entries == null ? new RedBlackTreeMap<TimeButComparable, FrontEntry>() : entries;
	}
	
//	/**
//	 * Finds the first entry in an alter's front history where the **start** timestamp is **after** a given timestamp
//	 * @param entries the list of entries to look through
//	 * @param timestamp timestamp to look for
//	 * @return -2 if error (no entries in map, given list=null, given list=empty), -1 if no matching entries, otherwise list index
//	 */
//	private int lookUpAfter(List<FrontEntry> entries, LocalDateTime timestamp) {
//		if (frontHistory.isEmpty() || entries == null || entries.isEmpty()) {
//			return -2;
//		}
//		int low = 0;
//	    int high = entries.size() - 1;
//	    int resultIndex = -1;
//
//	    while (low <= high) {
//	        int mid = low + (high - low) / 2;
//	        LocalDateTime current = entries.get(mid).start;
//
//	        if (!current.isBefore(timestamp)) {
//	            resultIndex = mid;
//	            low = mid + 1;
//	        } else {
//	            high = mid - 1;
//	        }
//	    }
//	    return resultIndex;
//	}
//	
//	/**
//	 * Finds the last entry in an alter's list where the **start** timestamp is **before** the given timestamp
//	 * @param entries the list of entries to look through
//	 * @param timestamp timestamp to compare entries against
//	 * @return -2 if error (no entries in map, given list=null, given list=empty), -1 if no matching entries, otherwise list index
//	 */
//	private int lookUpBefore(List<FrontEntry> entries, LocalDateTime timestamp) {
//		if (frontHistory.isEmpty() || entries == null || entries.isEmpty()) {
//			return -2;
//		}
//		int low = 0;
//	    int high = entries.size() - 1;
//	    int resultIndex = -1;
//
//	    while (low <= high) {
//	        int mid = low + (high - low) / 2;
//	        LocalDateTime current = entries.get(mid).start;
////	        System.out.println("" + current + " - " + timestamp);
////	        System.out.println(!current.isAfter(timestamp));
//
//	        if (!current.isAfter(timestamp)) {
//	            resultIndex = mid;
//	            high = mid - 1;
//	        } else {
//	            low = mid + 1;
//	        }
//	    }
//	    return resultIndex;
//	}
	
	private List<FrontEntry> beforeSearchHelper(BinarySearchTreeMap<TimeButComparable, FrontEntry> entries, LocalDateTime before, int num) {
		if (entries == null || entries.isEmpty()) {
			return null;
		}
		// list of matches
		List<FrontEntry> matches = new ArrayList<FrontEntry>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, FrontEntry>> cursor = entries.lookUp(entries.root(), new TimeButComparable(before));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is before the requested timestamp
		if (cursor.getElement() != null && !cursor.getElement().getValue().start.isAfter(before)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages before the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, FrontEntry>> entryToAdd = entries.inorderPredecessor(cursor);
			// if its null, there are no more messages
			if (entryToAdd == null) {
				// and we can duck out
				return matches;
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (entryToAdd.getElement() != null && !entryToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(entryToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = entryToAdd;
		}
		// return the list of matches
		return matches;
	}
	
	/**
	 * Gets all entries for the given alter that are *before* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @param max num number of entries to get
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 * 
	 * TODO: idea, paginate and do another search for entries before the timestamp of the last entry on the previous page c:
	 */
	public List<FrontEntry> getFrontHistoryBefore(Alter alter, LocalDateTime before, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or if this chat is deleted
		if (num <= 0 || frontHistory.isEmpty()) {
			// do nothing
			return null;
		}
//		BinarySearchTreeMap<TimeButComparable, FrontEntry> entries = frontHistory.get(alter);
		return beforeSearchHelper(frontHistory.get(alter), before, num);
	}
	
	private List<FrontEntry> afterSearchHelper(BinarySearchTreeMap<TimeButComparable, FrontEntry> entries, LocalDateTime after, int num) {
		if (entries == null || entries.isEmpty()) {
			return null;
		}
		// list of matches
		List<FrontEntry> matches = new ArrayList<FrontEntry>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, FrontEntry>> cursor = entries.lookUp(entries.root(), new TimeButComparable(after));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is after the requested timestamp
		if (cursor.getElement() != null && !cursor.getElement().getValue().start.isBefore(after)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages after the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, FrontEntry>> entryToAdd = entries.inorderSuccessor(cursor);
			// if its null, there are no more messages
			if (entryToAdd == null) {
				// and we can duck out
				return matches.reversed();
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (entryToAdd.getElement() != null && !entryToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(entryToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = entryToAdd;
		}
		// return the list of matches
		return matches.reversed();
	}

	/**
	 * Gets all entries for the given alter that are *after* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @param max num number of entries to get
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 * 
	 * TODO: idea, paginate and do another search for entries before the timestamp of the last entry on the previous page c:
	 */
	public List<FrontEntry> getFrontHistoryAfter(Alter alter, LocalDateTime after, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || frontHistory.isEmpty()) {
			// do nothing
			return null;
		}
		return afterSearchHelper(frontHistory.get(alter), after, num);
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
		// yeah two different entry types i hate this too dont worry
		for (Map.Entry<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
			List<FrontEntry> entriesBefore = beforeSearchHelper(entry.getValue(), before, entry.getValue().size());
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
		// yeah two different entry types i hate this too dont worry
		for (Map.Entry<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
			List<FrontEntry> entriesBefore = afterSearchHelper(entry.getValue(), after, entry.getValue().size());
			if (!entriesBefore.isEmpty()) {
				allEntries.put(alter, entriesBefore);
			}
		}
		return allEntries;
	}
}
