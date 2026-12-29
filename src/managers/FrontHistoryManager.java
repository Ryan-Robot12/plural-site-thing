package managers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;
import data.TimeButComparable;
import edu.ncsu.csc316.dsa.Position;

/**
 * Class for managing front history. Goals
 * view front history (done, easy)
 * edit front history entries
 * delete front history entries (done, easyish)
 * search (by alter, front type, date/time, note content)
 * 
 * TODO: rework to only load from file when called -> dump after
 */
public class FrontHistoryManager {
	// List<FrontEntry> will be sorted oldest -> most recent (addLast is very efficient)
	// but reversed() when passing to the user
	/**
	 * Map of alters to a list of their front entries
	 */
	private Map<Alter, List<FrontEntry>> frontHistory;
	private int numTypeThreadsWorking = 0;
	private int numContentThreadsWorking = 0;
	private final Lock lock = new ReentrantLock();
	private int numEntries = 0;
	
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
		this(new HashMap<Alter, List<FrontEntry>>());
	}
	
	/**
	 * Constructs a new front history manager with an initial map of entries
	 * @param initialEntries initial map of alter:list of front entries
	 */
	public FrontHistoryManager(Map<Alter, List<FrontEntry>> initialEntries) {
		for (List<FrontEntry> entries : initialEntries.values()) {
			this.numEntries += entries.size();
		}
		this.frontHistory = initialEntries;
	}
	
	/**
	 * Removes a given entry from the alter's map of entries
	 * @param entry entry to remove
	 * @return True if the removal was successful, false if the entry was not in the given alter's list
	 */
	public boolean removeEntry(FrontEntry entry) {
		if (entry == null) {
			return false;
		}
//		BinarySearchTreeMap<TimeButComparable, List<FrontEntry>> toRemoveFromMap = frontHistory.get(entry.alter);
		List<FrontEntry> toRemoveFrom = frontHistory.get(entry.alter);
		if (toRemoveFrom == null) {
			return false;
		}
		boolean res = toRemoveFrom.remove(entry);
		if (res) {
			this.numEntries--;
		}
		return res;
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
		this.numEntries++;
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
//		System.out.println("alter: " + alter + " numEntries=" + (entries == null ? "null" : entries.size()));
		return entries == null ? new ArrayList<FrontEntry>() : entries.reversed();
	}
	
	private List<FrontEntry> beforeSearchHelper(List<FrontEntry> entries, LocalDateTime before) {
		// list of matches
		List<FrontEntry> empty = new ArrayList<FrontEntry>();
		if (entries == null || entries.isEmpty()) {
			return empty;
		}
		int low = 0;
        int high = entries.size() - 1;
        int resultIndex = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            LocalDateTime current = entries.get(mid).start;

            if (!current.isAfter(before)) {
                resultIndex = mid; // Valid candidate; check if a later one also qualifies
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        if (resultIndex < 0) {
        	return empty;
        }

//        return resultIndex;
		// return the list of matches
		return entries.subList(0, resultIndex + 1).reversed();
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
	public List<FrontEntry> getFrontHistoryBefore(Alter alter, LocalDateTime before) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or if this chat is deleted
		if (frontHistory.isEmpty()) {
			// do nothing
			return new ArrayList<FrontEntry>();
		}
//		BinarySearchTreeMap<TimeButComparable, FrontEntry> entries = frontHistory.get(alter);
		return beforeSearchHelper(frontHistory.get(alter), before);
	}
	
	private List<FrontEntry> afterSearchHelper(List<FrontEntry> entries, LocalDateTime after) {
		// list of matches
		List<FrontEntry> empty = new ArrayList<FrontEntry>();
		if (entries == null || entries.isEmpty()) {
			return empty;
		}
		int low = 0;
        int high = entries.size() - 1;
        int resultIndex = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            LocalDateTime current = entries.get(mid).start;

            if (!current.isBefore(after)) {
                resultIndex = mid; // Valid candidate; check if a later one also qualifies
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        if (resultIndex < 0) {
        	return empty;
        }

//        return resultIndex;
		// return the list of matches
        //		return entries.subList(resultIndex, entries.size() - 1).reversed();
		return entries.subList(resultIndex, entries.size()).reversed();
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
	public List<FrontEntry> getFrontHistoryAfter(Alter alter, LocalDateTime after) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (frontHistory.isEmpty()) {
			// do nothing
			return new ArrayList<FrontEntry>();
		}
		return afterSearchHelper(frontHistory.get(alter), after);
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
		for (Map.Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			Alter alter = entry.getKey();
			List<FrontEntry> entriesBefore = beforeSearchHelper(entry.getValue(), before);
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
			List<FrontEntry> entriesBefore = afterSearchHelper(entry.getValue(), after);
			if (!entriesBefore.isEmpty()) {
				allEntries.put(alter, entriesBefore);
			}
		}
		return allEntries;
	}
	
	public boolean isTypeSearching() {
		return this.numTypeThreadsWorking() > 0;
	}
	
	private int numTypeThreadsWorking() {
		lock.lock();
		int numWorking = this.numTypeThreadsWorking;
		lock.unlock();
		return numWorking;
	}
	
	private void incrementTypeThreadsWorking() {
		lock.lock();
		this.numTypeThreadsWorking++;
		lock.unlock();
	}
	
	private void decrementTypeThreadsWorking() {
		lock.lock();
		this.numTypeThreadsWorking--;
		lock.unlock();
	}
	
	public boolean isContentSearching() {
		return this.numContentThreadsWorking() > 0;
	}
	
	private int numContentThreadsWorking() {
		lock.lock();
		int numWorking = this.numContentThreadsWorking;
		lock.unlock();
		return numWorking;
	}
	
	private void incrementContentThreadsWorking() {
		lock.lock();
		this.numContentThreadsWorking++;
		lock.unlock();
	}
	
	private void decrementContentThreadsWorking() {
		lock.lock();
		this.numContentThreadsWorking--;
		lock.unlock();
	}
	
//	private List<FrontEntry> getAllEntriesInList() {
//		List<FrontEntry> items = Collections.synchronizedList(new ArrayList<FrontEntry>());
//		for (List<FrontEntry> entries : this.frontHistory.values()) {
//			items.addAll(entries);
//		}
//		return items;
//	}
//	 the following code was written by Google's Gemini, I take no credit/blame for this:
    private <T> List<List<T>> partitionEvenly(List<T> list, int maxChunks) {
        int total = list.size();
        int numChunks = Math.min(total, maxChunks);
        int baseSize = total / numChunks;
        int remainder = total % numChunks;

        List<List<T>> chunks = new ArrayList<>(numChunks);
        int start = 0;

        for (int i = 0; i < numChunks; i++) {
            int chunkSize = baseSize + (i < remainder ? 1 : 0);
            int end = start + chunkSize;
            // Copy into a new ArrayList so downstream mutation won't affect backing list/sublist views
            chunks.add(new ArrayList<>(list.subList(start, end)));
            start = end;
        }

        return chunks;
    }

	public List<FrontEntry> searchByType(Alter alter, FrontStatus type) {
		List<FrontEntry> alterEntries = frontHistory.get(alter);
		if (alterEntries == null) {
			return new ArrayList<FrontEntry>();
		}

        List<FrontEntry> results = new ArrayList<FrontEntry>();
        
		Runnable thread = () -> this.searchByTypeWorker(alterEntries, type, results);
		
        ExecutorService executor = Executors.newSingleThreadExecutor();
    	executor.submit(thread);
        
		this.incrementTypeThreadsWorking();
        return results;
    }
	
	public List<FrontEntry> searchByContent(Alter alter, String content) {
		List<FrontEntry> alterEntries = frontHistory.get(alter);
		if (alterEntries == null) {
			return new ArrayList<FrontEntry>();
		}
		int nthreads = Math.min(1, Math.max(alterEntries.size() / 80, 3));
		return this.searchByContentHelper(alterEntries, content, nthreads);
    }
	
	private List<FrontEntry> searchByContentHelper(List<FrontEntry> entries, String content, int numThreads) {
		if (entries == null) {
			return new ArrayList<FrontEntry>();
		}

        List<FrontEntry> results = Collections.synchronizedList(new ArrayList<FrontEntry>());
        List<List<FrontEntry>> chunks = this.partitionEvenly(entries, numThreads);
		
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        for (int i = 0; i < numThreads; i++) {
        	List<FrontEntry> chunk = chunks.get(i);
        	executor.submit(() -> this.searchByContentWorker(chunk, content, results));
            this.incrementContentThreadsWorking();
        }
        
        return results;
	}

	private void searchByTypeWorker(List<FrontEntry> listToCheck, FrontStatus type, List<FrontEntry> toAddTo) {
		for (FrontEntry check : listToCheck) {
			if (check.type.equals(type)) {
				toAddTo.addLast(check);
			}
		}
		this.decrementTypeThreadsWorking();
	}

	// TODO: do a fancier search thats more efficient maybe
	private void searchByContentWorker(List<FrontEntry> listToCheck, String content, List<FrontEntry> toAddTo) {
		for (FrontEntry check : listToCheck) {
			if (check.note.toLowerCase().contains(content.toLowerCase())) {
				toAddTo.addLast(check);
			}
		}
		this.decrementContentThreadsWorking();
	}
	
	public int numEntries() {
		return this.numEntries;
	}
	
	public Map<Alter, List<FrontEntry>> searchByType(FrontStatus type) {
		Map<Alter, List<FrontEntry>> results = new HashMap<Alter, List<FrontEntry>>();
		if (frontHistory.isEmpty() || numEntries() == 0) {
			return results;
		}
		int numThreads = Math.max(1, Math.min(frontHistory.size() / 4, 3));
		
		
		ExecutorService executor = Executors.newFixedThreadPool(numThreads);
		List<Runnable> threads = new ArrayList<Runnable>();
		
		for (Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			// TODO: i don't think I need to use a Collections.synchronizedMap() for this map because i'm just modifying entries
			List<FrontEntry> resultsForThisEntry = Collections.synchronizedList(new ArrayList<FrontEntry>());
			results.put(entry.getKey(), resultsForThisEntry);
			threads.addLast(() -> this.searchByTypeWorker(entry.getValue(), type, resultsForThisEntry));
		}
		
        for (int i = 0; i < frontHistory.size(); i++) {
    		this.incrementTypeThreadsWorking();
        	executor.submit(threads.get(i));
        }
		
		return results;
	}
	
	public Map<Alter, List<FrontEntry>> searchByContent(String content) {
		Map<Alter, List<FrontEntry>> results = new HashMap<Alter, List<FrontEntry>>();
		if (frontHistory.isEmpty() || numEntries() == 0) {
			return results;
		}
		int numThreads = Math.max(1, Math.min(frontHistory.size() / 3, 6));
		
		
		ExecutorService executor = Executors.newFixedThreadPool(numThreads);
		List<Runnable> threads = new ArrayList<Runnable>();
		
		for (Entry<Alter, List<FrontEntry>> entry : frontHistory.entrySet()) {
			// TODO: i don't think I need to use a Collections.synchronizedMap() for this map because i'm just modifying entries
			List<FrontEntry> resultsForThisEntry = Collections.synchronizedList(new ArrayList<FrontEntry>());
			results.put(entry.getKey(), resultsForThisEntry);
			threads.addLast(() -> this.searchByContentWorker(entry.getValue(), content, resultsForThisEntry));
		}
		
        for (int i = 0; i < frontHistory.size(); i++) {
    		this.incrementContentThreadsWorking();
        	executor.submit(threads.get(i));
        }
		
		return results;
	}
}
