package managers;

import java.time.LocalDateTime;
import java.util.*;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;
import data.TimeButComparable;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;

/**
 * Helper class for managing front entries and front history
 */
public class FrontManager {
	/**
	 * Manager of front history, used when removing an alter from front to add a new entry
	 */
	private FrontHistoryManager historyManager;
	/**
	 * A map of alters:frontEntry to keep track of current front statuses
	 */
	private Map<Alter, FrontEntry> currentFrontStatus;
	
	/**
	 * Creates a new FrontManager with an empty map
	 */
	public FrontManager() {
		this(new FrontHistoryManager());
	}
	
	/**
	 * Creates a new FrontManager with a given history manager
	 * @param historyManager history manager, maybe even preloaded with entries
	 */
	public FrontManager(FrontHistoryManager historyManager) {
		this(new HashMap<Alter, FrontEntry>(), historyManager);
	}
	
	/**
	 * Creates a new FrontManager with a given history manager and current status
	 * @param currentFrontStatus a Map of alters:frontEntries that represents the current front landscape
	 * @param historyManager history manager, maybe even preloaded with entries
	 */
	public FrontManager(Map<Alter, FrontEntry> currentFrontStatus, FrontHistoryManager historyManager) {
		this.currentFrontStatus = currentFrontStatus;
		this.historyManager = historyManager;
	}

	/**
	 * Adds an alter to the current front map. Additionally, if they were already in the map, removes the entry
	 * that was already present, ends it, and adds it into the FrontHistoryManager entries
	 * @param alter alter to add
	 * @param status front status (fronting, cofronting, co-con, passive influence)
	 * @param note any notes the user had
	 */
	public void addAlterToFront(Alter alter, FrontStatus status, String note) {
		FrontEntry old = currentFrontStatus.get(alter);
		// if the alter was already in front
		if (old != null) {
			// if the front type is the same, do nothing
			if (old.type == status) {
				return;
			// if the front type is different, add the old entry to the history manager
			} else {
				old.end = LocalDateTime.now();
				historyManager.addEntry(old);
			}
		}
		// add the new entry to the map
		currentFrontStatus.put(alter, new FrontEntry(alter, status, note));
	}

	/**
	 * Removes an alter from the map of front statuses
	 * @param alter alter to remove
	 * @return True if the alter was in the front map
	 */
	public boolean removeAlterFromFront(Alter alter) {
		FrontEntry removed = currentFrontStatus.remove(alter);
		if (removed == null) {
			return false;
		}
		removed.end = LocalDateTime.now();
		historyManager.addEntry(removed);
		return true;
	}
	
	/**
	 * Gets a list of the current front landscape
	 * @return a Map of alters:front statuses
	 */
	public Set<Alter> getCurrentFronters() {
		return currentFrontStatus.keySet();
	}
	
	/**
	 * Gets a list of the current front landscape
	 * @return a Map of alters:front statuses
	 */
	public FrontEntry getCurrentFrontStatus(Alter alter) {
		return currentFrontStatus.get(alter);
	}
	
	/**
	 * Gets all entries in the FrontHistoryManager database
	 * @return a Map of alter:list<FrontEntry>
	 */
	public Map<Alter, BinarySearchTreeMap<TimeButComparable, FrontEntry>> getFrontHistory() {
		return historyManager.getAllFrontHistory();
	}
	
	/**
	 * Gets the front history for a specific alter
	 * @param alter alter to get history for
	 * @return null if they have no entries, otherwise List<FrontEntry>
	 */
	public Iterable<FrontEntry> getFrontHistory(Alter alter) {
		BinarySearchTreeMap<TimeButComparable, FrontEntry> entries = historyManager.getFrontHistory(alter);
		return entries == null ? new ArrayList<FrontEntry>() : entries.values();
	}
	
	public List<FrontEntry> getFrontHistoryList(Alter alter) {
		return historyManager.getFrontHistoryList(alter);
	}

	/**
	 * Gets all entries for the given alter that are *before* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1). Maximum is 10
	 */
	public List<FrontEntry> getFrontHistoryBefore(Alter alter, LocalDateTime timestamp) {
		return getFrontHistoryBefore(alter, timestamp, 10);
	}

	/**
	 * Gets all entries for the given alter that are *before* the given timestamp
	 * @param alter alter to look up history for
	 * @param before timestamp to match
	 * @param num maximum number of entries to get
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 */
	public List<FrontEntry> getFrontHistoryBefore(Alter alter, LocalDateTime timestamp, int num) {
		return historyManager.getFrontHistoryBefore(alter, timestamp, num);
	}
	
	/**
	 * Gets all entries for the given alter that are *after* the given timestamp
	 * @param alter alter to look up history for
	 * @param timestamp timestamp to match
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 */
	public List<FrontEntry> getFrontHistoryAfter(Alter alter, LocalDateTime timestamp) {
		return getFrontHistoryAfter(alter, timestamp, 10);
	}
	
	/**
	 * Gets all entries for the given alter that are *after* the given timestamp
	 * @param alter alter to look up history for
	 * @param timestamp timestamp to match
	 * @return ArrayList[FrontEntry] of matching entries, sorted from most recent (at index 0) -> oldest (size() - 1)
	 */
	public List<FrontEntry> getFrontHistoryAfter(Alter alter, LocalDateTime timestamp, int num) {
		return historyManager.getFrontHistoryAfter(alter, timestamp, num);
	}
	
	/**
	 * Gets and returns a Map of all alters' entries where the *start* timestamp is *before* the given timestamp.
	 * 
	 * Alters that have no matching entries will not be included in the returned map!
	 * @param timestamp timestamp to match against
	 * @return Map[Alter, List[FrontEntry]] where each List is sorted in descending (most recent -> oldest) order
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistoryBefore(LocalDateTime timestamp) {
		return historyManager.getAllFrontHistoryBefore(timestamp);
	}

	/**
	 * Gets and returns a Map of all alters' entries where the *start* timestamp is *after* the given timestamp.
	 * 
	 * Alters that have no matching entries will not be included in the returned map!
	 * @param timestamp timestamp to match against
	 * @return Map[Alter, List[FrontEntry]] where each List is sorted in descending (most recent -> oldest) order
	 */
	public Map<Alter, List<FrontEntry>> getAllFrontHistoryAfter(LocalDateTime timestamp) {
		return historyManager.getAllFrontHistoryAfter(timestamp);
	}
}
