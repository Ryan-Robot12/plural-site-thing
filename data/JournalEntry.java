package data;

import java.time.LocalDateTime;
import java.util.*;

import core.Alter;

public class JournalEntry {

	public LocalDateTime timestamp;
	public Alter alter;
	public String entryData;
	public List<String> attachments;
	public boolean deleted;
	public boolean archived;
	public int id;
	
	public JournalEntry(Alter alter, String entry, int id) {
		this(alter, entry, new ArrayList<String>(), id);
	}
	
	public JournalEntry(Alter alter, String entry, List<String> attachments, int id) {
		this(alter, entry, LocalDateTime.now(), attachments, false, id);
	}

	public JournalEntry(Alter alter, String entry, LocalDateTime timestamp, List<String> attachments, boolean archived, int id) {
		this.alter = alter;
		this.entryData = entry;
		this.timestamp = LocalDateTime.now();
		this.attachments = attachments;
		this.archived = archived;
		this.deleted = false;
		this.id = id;
	}
	
	public void delete() {
		this.deleted = true;
	}
}
