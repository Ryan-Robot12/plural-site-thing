package core;

import java.time.LocalDateTime;
import java.util.*;

import data.Attachment;
import data.JournalEntry;

public class Journal {
	private int nextEntryID = 0;
	private Alter alter;
	private List<JournalEntry> entries;
	
	public Journal() {
		this(null);
	}
	
	public Journal(Alter alter) {
		this(alter, new ArrayList<JournalEntry>());
	}
	
	public Journal(Alter alter, List<JournalEntry> initialEntries) {
		this.alter = alter;
		this.entries = initialEntries;
		this.nextEntryID = initialEntries.size();
	}
	
	public void setAlter(Alter alter) {
		this.alter = alter;
	}
	
	public Alter getAlter() {
		return this.alter;
	}

	public void makeEntry(String entry, LocalDateTime timestamp, List<Attachment> attachments, boolean archived) {
		entries.addLast(new JournalEntry(this.alter, entry, timestamp, attachments, archived, nextEntryID++));
	}
	
	public void makeEntry(String entry) {
		entries.addLast(new JournalEntry(this.alter, entry, nextEntryID++));
	}
	
	public void makeEntry(String entry, List<Attachment> attachments) {
		entries.addLast(new JournalEntry(this.alter, entry, attachments, nextEntryID++));
	}

	public List<JournalEntry> getAllEntries() {
		return entries;
	}
	
	// TODO: potential O(n) delete
	// TODO: maybe do the map thing
	public boolean deleteEntry(JournalEntry entry) {
		return entries.remove(entry);
	}
}
