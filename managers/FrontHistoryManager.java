package managers;

import java.io.*;
import java.util.*;

import core.Alter;
import data.FrontEntry;

public class FrontHistoryManager {

	private Map<Alter, FrontEntry> frontHistory;
	private Map<Alter, FrontEntry> coFrontHistory;
	private Map<Alter, FrontEntry> coConciousHistory;
	private Map<Alter, FrontEntry> passiveInfluenceHistory;

	public void addAlterToFront(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public void addAlterToCoFront(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public void addAlterToPassiveInfluence(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public void removeAlterFromFront(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public void removeAlterFromCoFront(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public void removeAlterFromPassiveInfluence(Alter alter, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public Map<Alter, FrontEntry> getFrontHistory() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<FrontEntry> getFrontHistory(Alter alter) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public Map<Alter, FrontEntry> getCoFrontHistory() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<FrontEntry> getCoFrontHistory(Alter alter) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public Map<Alter, FrontEntry> getPassiveInfluenceHistory() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<FrontEntry> getPassiveInfluenceHistory(Alter alter) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

}
