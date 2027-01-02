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
	 * Title of this entry
	 */
	public String title;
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
	 * Index of this entry in the list
	 */
	public int index;
	
	/**
	 * Creates a new journal entry
	 * @param alter
	 * @param entry
	 * @param id
	 */
	public JournalEntry(Alter alter, String title, String entry, int id) {
		this(alter, title, entry, new ArrayList<Attachment>(), id);
	}
	
	public JournalEntry(Alter alter, String title, String entry, List<Attachment> attachments, int id) {
		this(alter, title, entry, LocalDateTime.now(), attachments, false, id);
	}

	public JournalEntry(Alter alter, String title, String entry, LocalDateTime timestamp, List<Attachment> attachments, boolean archived, int id) {
		this.alter = alter;
		this.title = title;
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
		if (this.hasAttachments()) {
			for (Attachment a : this.attachments) {
				a.delete();
			}
		}
	}
	
	public boolean isDeleted() {
		return this.deleted;
	}
	
	public void archive() {
		this.archived = true;
	}
	
	public void unarchive() {
		this.archived = false;
	}
	
	public boolean isArchived() {
		return this.archived;
	}
	
	public String getContent() {
		return this.entryData;
	}
	
	public List<Attachment> getAttachments() {
		return this.attachments;
	}
	
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "<alter=" + this.alter + ", content=" + this.getContent() + ", numAttachments=" + this.attachments.size() + ">";
	}
}
