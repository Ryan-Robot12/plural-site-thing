package managers;

import java.time.LocalDateTime;
import java.util.*;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;

public class FrontManager {
	private FrontHistoryManager historyManager;
	private Map<Alter, FrontEntry> currentFrontStatus;
	
	public FrontManager() {
		this(new FrontHistoryManager());
	}
	
	public FrontManager(FrontHistoryManager historyManager) {
		this(new HashMap<Alter, FrontEntry>(), historyManager);
	}
	
	public FrontManager(Map<Alter, FrontEntry> currentFrontStatus, FrontHistoryManager historyManager) {
		this.currentFrontStatus = currentFrontStatus;
		this.historyManager = historyManager;
	}

	public void addAlterToFront(Alter alter, FrontStatus status, String note) {
		FrontEntry old = currentFrontStatus.put(alter, new FrontEntry(alter, status, note));
		if (old != null) {
			old.end = LocalDateTime.now();
			historyManager.addEntry(old);
		}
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
	
	public Map<Alter, FrontEntry> getCurrentFrontStatus() {
		return currentFrontStatus;
	}
	
	public Map<Alter, List<FrontEntry>> getFrontHistory() {
		return historyManager.getFrontHistory();
	}
	
	public List<FrontEntry> getFrontHistory(Alter alter) {
		return historyManager.getFrontHistory(alter);
	}
}
