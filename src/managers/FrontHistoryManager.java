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
 * delete front history entries (done, easyish)
 * search (by alter, front type, date/time, note content)
 * 
 * TODO: allow multiple entries at same timestamp
 */
public class FrontHistoryManager {
	// NOTE: Entry<K, V> is from the DataStructures.jar file
	// while Map.Entry<K, V> is from java.util
	// I hate it too, but I don't trust my hash maps enough c:
	/**
	 * Map of alters to a list of their front entries
	 */
//	private Map<Alter, BinarySearchTreeMap<TimeButComparable, List<FrontEntry>>> frontHistory;
	private Map<Alter, List<FrontEntry>> frontHistory;
	// TODO: maybe just switch to Map<Alter, List<FrontEntry>> lmao
	/**
	 * data structure thinking:
	 * searching for note content+front type will always be slow (O(n))
	 * arraylist:
	 * 	pros: amortized addLast is efficient (O(1)). simple. efficient (O(logn)) search time (binary search for dates/IDs)
	 *  cons: expensive (O(n)) remove operations
	 * java's doubly linked list:
	 * 	pros: very efficient (O(1)) add/remove first/last. 
	 * 	cons: inefficient (O(n)) search/remove/add to the middle due to iterating over all elements to get there
	 * positional list: pros:
	 * 	each frontentry can keep track of own position. very efficient add/remove (O(1)). can also use map to keep track of positions.
	 * 	cons: inefficient searching/cataloguing by time ((O(n))
	 * search tree map:
	 * 	pros: efficient (O(logn)) add/remove/search
	 * 	cons: memory usage, and i dont like having map -> map -> list instead of just a map -> list for example
	 */
	// i think i just do arraylist
	
	/**
	 * Constructs a new front history manager with a blank map of entries
	 */
	public FrontHistoryManager() {
//		this(new HashMap<Alter, BinarySearchTreeMap<TimeButComparable, List<FrontEntry>>>());
		this(new HashMap<Alter, List<FrontEntry>>());
	}
	
	/**
	 * Constructs a new front history manager with an initial map of entries
	 * @param initialEntries initial map of alter:list of front entries
	 */
//	public FrontHistoryManager(Map<Alter, BinarySearchTreeMap<TimeButComparable, List<FrontEntry>>> initialEntries) {
	public FrontHistoryManager(Map<Alter, List<FrontEntry>> initialEntries) {
		this.frontHistory = initialEntries;
	}
	
	/**
	 * Removes a given entry from the alter's map of entries
	 * @param entry entry to remove
	 * @return True if the removal was successful, false if either: the removed entry != the given entry, or the entry was not in the given alter's list
	 */
	public boolean removeEntry(FrontEntry entry) {
//		BinarySearchTreeMap<TimeButComparable, List<FrontEntry>> toRemoveFromMap = frontHistory.get(entry.alter);
		List<FrontEntry> toRemoveFrom = frontHistory.get(entry.alter);
		if (toRemoveFrom == null) {
			return false;
		}
		return toRemoveFrom.remove(entry);
	}

	/**
	 * Adds an entry to the given alter's history
	 * @param entry entry to add
	 */
	public void addEntry(FrontEntry entry) {
//		BinarySearchTreeMap<TimeButComparable, List<FrontEntry>> alterEntries = frontHistory.get(entry.alter);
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
	 * @return a Map of alter:map of front entries sorted by *start* timestamp
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistory() {
		return frontHistory;
	}

	/**
	 * Gets the front history for a specific alter
	 * @param alter alter to get history for
	 * @return BinarySearchTreeMap[TimeButComparable, FrontEntry] of entries from the given alter. Can be empty
	 */
	public List<FrontEntry> getFrontHistory(Alter alter) {
		List<FrontEntry> entries = frontHistory.get(alter);
//		System.out.println("alter: " + alter + " numEntries=" + entries.size());
		return entries == null ? new ArrayList<FrontEntry>() : entries.reversed();
	}
	
	private List<FrontEntry> beforeSearchHelper(BinarySearchTreeMap<TimeButComparable, FrontEntry> entries, LocalDateTime before, int num) {
		if (entries == null || entries.isEmpty()) {
			return new ArrayList<FrontEntry>();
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
			return new ArrayList<FrontEntry>();
		}
//		BinarySearchTreeMap<TimeButComparable, FrontEntry> entries = frontHistory.get(alter);
		return beforeSearchHelper(frontHistory.get(alter), before, num);
	}
	
	private List<FrontEntry> afterSearchHelper(BinarySearchTreeMap<TimeButComparable, FrontEntry> entries, LocalDateTime after, int num) {
		if (entries == null || entries.isEmpty()) {
			return new ArrayList<FrontEntry>();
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
			return new ArrayList<FrontEntry>();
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
		for (Map.Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
			List<FrontEntry> entriesBefore = afterSearchHelper(entry.getValue(), after, entry.getValue().size());
			if (!entriesBefore.isEmpty()) {
				allEntries.put(alter, entriesBefore);
			}
		}
		return allEntries;
	}
}
