package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import data.JournalEntry;
import util.BinarySearch;

/**
 * Class for keeping track of a journal of an alter
 */
public class Journal {
	/**
	 * Keeps track of how many journals there are, to assign unique IDs
	 */
	public static int numJournals = 0;
	/**
	 * Alter this journal is for
	 */
	private Alter alter;
	/**
	 * List of entries
	 */
	private List<JournalEntry> entries;
	/**
	 * Flag for whether or not this journal has been archived
	 */
	private boolean archived;
	/**
	 * Flag for whether or not this journal has been marked for deletion
	 */
	private boolean deleted;
	/**
	 * ID of this journal
	 */
	private int id;
	// future feature?
//	private int currentSearchIndex = -1;
	/**
	 * Number of deleted entries
	 */
	private int numDeletedEntries = 0;
	/**
	 * Helper to search by time
	 */
	private BinarySearch<LocalDateTime> timeSearcher;
	/**
	 * Helper to search by entry ID
	 */
	private BinarySearch<Integer> idSearcher;
	
	/**
	 * Constructs a new blank Journal
	 */
	public Journal() {
		this(null, Journal.numJournals++);
	}
	
	/**
	 * Creates a blank journal for the given alter
	 * @param alter the alter
	 * @param id ID of this journal
	 */
	public Journal(Alter alter, int id) {
		this(alter, new ArrayList<JournalEntry>(), false, id);
	}

	/**
	 * Creates a new journal
	 * @param alter the first alter
	 * @param initialEntries a list of initial entries
	 * @param archived if this journal was archived
	 * @param id the ID of this journal
	 */
	public Journal(Alter alter, List<JournalEntry> initialEntries, boolean archived, int id) {
		this.alter = alter;
		this.entries = new ArrayList<JournalEntry>();
		for (JournalEntry entry : initialEntries) {
			if (!entry.alter.equals(alter)) {
				continue;
			}
			entry.index = this.entries.size();
			this.entries.addLast(entry);
		}
		this.archived = archived;
		this.deleted = false;
		this.id = id;
		this.timeSearcher = new BinarySearch<LocalDateTime>(Comparator.naturalOrder());
		this.idSearcher = new BinarySearch<Integer>(Comparator.naturalOrder());
	}
	
	public void setAlter(Alter alter) {
		this.alter = alter;
	}
	
	public int getID() {
		return this.id;
	}
	
	public boolean isArchived() {
		return this.archived;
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

	/**
	 * Marks this chat as deleted, and deletes all associated entries. Cannot be undone.
	 * Deleting all entries also deletes all attachments.
	 */
	public void delete() {
		this.deleted = true;
		for (JournalEntry entry : this.entries) {
			entry.delete();
		}
		this.numDeletedEntries = entries.size();
		this.entries = new ArrayList<JournalEntry>();
	}
	
	public Alter getAlter() {
		return alter;
	}
	
	public int makeEntry(String title, String message) {
		return this.makeEntry(title, message, null);
	}

	/**
	 * Registers a new entry in this journal, containing a list of attachments and a message
	 * @param message the new entry's contents
	 * @param attachmentPaths a list of attachments, if any
	 * @returns the ID of the new message, or -1 if the journal is archived/deleted
	 */
	public int makeEntry(String title, String message, List<String> attachmentPaths) {
		if (this.isArchived() || this.isDeleted()) {
			return -1;
		}
		if (message == null) {
			message = "";
		}
		JournalEntry newEntry = new JournalEntry(this.alter, title, message, this.numDeletedEntries + entries.size());
		this.entries.addLast(newEntry);
		newEntry.index = this.entries.size() - 1;
		return newEntry.id;
	}
	
	/**
	 * Helper method to let the BinarySearcher class do its work
	 * @param entry entry to get the ID for
	 * @return ID of that entry
	 */
	private Integer getEntryID(JournalEntry entry) {
		return (Integer)entry.id;
	}
	
	/**
	 * Helper method to let the BinarySearcher class do its work
	 * @param entry entry to get the timestamp for
	 * @return timestamp of that entry
	 */
	private LocalDateTime getEntryTimestamp(JournalEntry entry) {
		return entry.timestamp;
	}


	/**
	 * Deletes a message from this journal
	 * @param entry the entry to delete
	 * @returns true if successful, false if this journal is archived or the removal was unsuccessful
	 */
	public boolean deleteEntry(JournalEntry entry) {
		// if the entry cant exist or is already deleted, do nothing
		if (this.isDeleted() || this.isArchived() || entry == null || entry.isDeleted() || entry.index < 0 || entry.index >= this.entries.size()) {
			return false;
		}
		int index = entry.index;
		// get the entry at the supposed index
		JournalEntry toDelete = this.entries.get(index);
		// if the id does not match what is at the index of the entry
		if (toDelete.id != entry.id) {
			// maybe it got messed up, try another way lmao
			return this.deleteEntry(entry.id);
		} else {
			// if the IDs do match
			// remove the entry
			this.entries.remove(index);
			// update indices for the other entries
			for (int i = index; i < this.entries.size(); i++) {
				this.entries.get(i).index--;
			}
			// let the user know we're chill
			return true;
		}
	}

	/**
	 * Deletes a message from this journal
	 * @param entryID the ID of the entry to delete
	 * @returns true if successful, false if this journal is archived/deleted
	 */
	public boolean deleteEntry(int entryID) {
		// if the message id cannot exist or this chat is archived, do nothing
		if (entryID < 0 || this.isArchived() || this.isDeleted()) {
			return false;
		}
		// find where the entry is
		int index = this.idSearcher.search(this.entries, entryID, this::getEntryID);
		// sanity check
		if (index < 0 || index >= this.entries.size()) {
			return false;
		}
		// sanity check 2, do we have the right entry
		JournalEntry toDelete = this.entries.get(index);
		if (toDelete.id != entryID) {
			return false;
		}
		// delete the entry (deletes all attachments as well)
		toDelete.delete();
		// remove it from the array
		this.entries.remove(index);
		// update all entries indices
		for (int i = index; i < this.entries.size(); i++) {
			this.entries.get(i).index--;
		}
		// scuffed i hate this
		this.numDeletedEntries++;
		// let the user know we're chill
		return true;
	}
	
	/**
	 * Gets an entry by its ID
	 * @param id ID of the entry to get
	 * @return the matcing JournalEntry, or null if no match was found
	 */
	public JournalEntry getEntryByID(int id) {
		int index = this.idSearcher.search(this.entries, id, this::getEntryID);
		if (index < 0 || index >= this.entries.size()) {
			return null;
		}
		return this.entries.get(index);
	}

	/**
	 * Gets an iterable object over all of the entries in this journal in order of most recent -> latest
	 * @return Iterable<JournalEntry>, or null if this journal has been deleted
	 */
	public Iterable<JournalEntry> getAllEntriesIterable() {
		if (this.isDeleted()) {
			return null;
		}
		return entries.reversed();
	}

	/**
	 * Gets the list of all entries in this journal in order of most recent -> latest
	 * @return List<JournalEntry>, or null if this journal has been deleted
	 */
	public List<JournalEntry> getAllEntries() {
		if (this.isDeleted()) {
			return null;
		}
		return entries.reversed();
	}
	
	/**
	 * Gets the entry after the given entry
	 * @param entry entry to get the next entry for
	 * @return the next JournalEntry, or null if:
	 * there are no entrys, 
	 * this journal is deleted, 
	 * entry is null, 
	 * there are no more entrys
	 */
	public JournalEntry entryAfter(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted() || entry == null || entry.index + 1 >= this.entries.size()) {
			return null;
		}
		return this.entries.get(entry.index + 1);
	}
	
	/**
	 * Gets the entry before the given entry
	 * @param entry entry to get previous entry for
	 * @return the previous JournalEntry, or null if:
	 * there are no entrys, 
	 * this journal is deleted, 
	 * entry is null, 
	 * there are no more entrys
	 */
	public JournalEntry entryBefore(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted() || entry == null || entry.index - 1 < 0) {
			return null;
		}
		return this.entries.get(entry.index - 1);
	}

	/**
	 * Gets the entries after a given timestamp.
	 * @param after Timestamp to get all entries after
	 * @param num number of entries to get. Must be > 0, otherwise empty list
	 * @return ArrayList<JournalEntry> of max length num, sorted most recent -> oldest. Will be empty if:
	 * this journal is empty,
	 * num <= 0,
	 * this journal has been deleted
	 */
	public List<JournalEntry> getEntriesAfter(LocalDateTime after, int num) {
		// if there are no entries or the caller doesnt want entries for some reason
		// or this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<JournalEntry>();
		}
		if (!this.entries.getFirst().timestamp.isBefore(after)) {
			return this.entries.subList(Math.max(0, this.entries.size() - num), this.entries.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.entries, after, this::getEntryTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.entries.size()) {
			return new ArrayList<JournalEntry>();
		}
//		JournalEntry cursor = this.entries.get(lastIndexBefore);
//		while (lastIndexBefore > 0 && cursor != null && cursor.timestamp.isAfter(after)) {
//			cursor = this.entryBefore(cursor);
//			lastIndexBefore--;
//		}
		int fromIndex = Math.max(this.entries.size() - num, lastIndexBefore + 1);
		// return the list of matches
		return this.entries.subList(fromIndex, this.entries.size()).reversed();
	}

	/**
	 * Gets the entries before a given timestamp.
	 * @param after Timestamp to get all entries before
	 * @param num number of entries to get. Must be > 0, otherwise empty list
	 * @return ArrayList<JournalEntry> of max length num, sorted most recent -> oldest. Will be empty if:
	 * this journal is empty,
	 * num <= 0,
	 * this journal has been deleted
	 */
	public List<JournalEntry> getEntriesBefore(LocalDateTime before, int num) {
		// if there are no entries or the caller doesnt want entries for some reason
		// or this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<JournalEntry>();
		}
		if (!this.entries.getLast().timestamp.isAfter(before)) {
			return this.entries.subList(Math.max(this.entries.size() - num, 0), this.entries.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.entries, before, this::getEntryTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.entries.size()) {
			return new ArrayList<JournalEntry>();
		}
		while (lastIndexBefore > 0 && !this.entries.get(lastIndexBefore).timestamp.isBefore(before)) {
			lastIndexBefore--;
		}
		// return the list of matches
        int clampedEnd = Math.min(lastIndexBefore, this.entries.size() - 1);
        int toIndex = clampedEnd + 1;
        int fromIndex = Math.max(0, toIndex - num);

		return this.entries.subList(fromIndex, toIndex).reversed();
	}
	
	/**
	 * Gets the latest entries in this journal.
	 * @param num number of entries to get
	 * @return a List<JournalEntry> that can be empty, or null if num <= 0 or if this journal is deleted. 
	 * List is sorted most recent -> oldest
	 */
	public List<JournalEntry> getLatestEntries(int num) {
		// validate number of entries
		if (num <= 0 || this.isDeleted()) {
			return null;
		}
		// can we save ourselves some work
		if (entries.isEmpty()) {
			return new ArrayList<JournalEntry>();
		}
		// (max + 1) - (check to not indexerror) - 1
		// essentially, max index - num entry desired
		int fromIndex = this.entries.size() - Math.min(num, this.entries.size() - 1) - 1;
		return this.entries.subList(fromIndex, this.entries.size()).reversed();
	}


	/**
	 * Gets the latest entries (max: 10) in this journal that contain the given characters.
	 * @param content the content to search for
	 * @return a List<JournalEntry> that can be empty, or null if num <= 0 or if this journal is deleted.
	 * List is sorted most recent -> oldest
	 */
	public List<JournalEntry> search(String content) {
		return this.search(content, 10);
	}

	/**
	 * Gets the latest entries in this journal that contain the given characters.
	 * @param content the content to search for
	 * @param maxNum maximum number of entries to get
	 * @return a List<JournalEntry> that can be empty, or null if num <= 0 or if this journal is deleted.
	 * List is sorted most recent -> oldest
	 */
	public List<JournalEntry> search(String content, int num) {
		if (this.isDeleted() || content == null) {
			return null;
		}
		if (entries.isEmpty() || num <= 0) {
			return new ArrayList<JournalEntry>();
		}
		content = content.toLowerCase();
//		this.currentSearchIndex = 0;
		List<JournalEntry> matches = new ArrayList<JournalEntry>();
		for (JournalEntry entry : entries) {
			if (entry.getContent().toLowerCase().contains(content) || entry.title.toLowerCase().contains(content)) {
				matches.addLast(entry);
				if (matches.size() >= num) {
					return matches;
				}
			}
//			this.currentSearchIndex++;
		}
		return matches.reversed();
	}
	
	/**
	 * Gets the number of entries sent in this journal
	 * @return number of entries in this journal
	 */
	public int numEntries() {
		return this.entries.size();
	}
	
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Journal)) {
			return false;
		}
		return ((Journal)o).getID() == this.getID();
	}
}
