package managers;

import java.io.*;
import java.util.*;

import core.Alter;
import data.FrontEntry;

public class FrontHistoryManager {

	private Map<Alter, List<FrontEntry>> frontHistory;

	public void addEntry(FrontEntry entry) {
		List<FrontEntry> alterEntries = frontHistory.get(entry.alter);
		if (alterEntries == null) {
			alterEntries = new ArrayList<FrontEntry>();
			frontHistory.put(entry.alter, alterEntries);
			alterEntries = frontHistory.get(entry.alter);
		}
		alterEntries.addLast(entry);
	}
	
	public Map<Alter, List<FrontEntry>> getFrontHistory() {
		return frontHistory;
	}

	public List<FrontEntry> getFrontHistory(Alter alter) {
		return frontHistory.get(alter);
	}
}
