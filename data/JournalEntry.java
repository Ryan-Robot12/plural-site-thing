package data;

import java.time.LocalDateTime;
import java.util.*;

import core.Alter;

/**
 * Helper class to represent a given entry in a given alter's journal
 */
public class JournalEntry {
	/**
	 * When (Server time) the entry was made
	 */
	public LocalDateTime timestamp;
	/**
	 * Which alter made it
	 */
	public Alter alter;
	/**
	 * What the alter wrote
	 */
	public String entryData;
	/**
	 * List of attachments (or null)
	 */
	public List<Attachment> attachments;
	/**
	 * If this entry has been deleted (if true, will not be saved to disk, and will be lost on server restart)
	 */
	public boolean deleted;
	/**
	 * If this entry has been archived (will NOT be deleted)
	 */
	public boolean archived;
	/**
	 * ID of this entry
	 */
	public int id;
	
	/**
	 * Creates a new journal entry
	 * @param alter
	 * @param entry
	 * @param id
	 */
	public JournalEntry(Alter alter, String entry, int id) {
		this(alter, entry, new ArrayList<Attachment>(), id);
	}
	
	public JournalEntry(Alter alter, String entry, List<Attachment> attachments, int id) {
		this(alter, entry, LocalDateTime.now(), attachments, false, id);
	}

	public JournalEntry(Alter alter, String entry, LocalDateTime timestamp, List<Attachment> attachments, boolean archived, int id) {
		this.alter = alter;
		this.entryData = entry;
		this.timestamp = LocalDateTime.now();
		this.attachments = attachments;
		this.archived = archived;
		this.deleted = false;
		this.id = id;
	}
	
	public boolean hasAttachments() {
		return this.attachments != null && !this.attachments.isEmpty();
	}
	
	public void delete() {
		this.deleted = true;
	}
}
