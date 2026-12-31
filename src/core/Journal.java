package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import data.JournalEntry;
import data.TimeButComparable;
import util.BinarySearch;

/**
 * Class for keeping track of a journal of an alter
 * TODO: switch to ArrayList
 * TODO: allow JournalEntry to have a title and content, not just title
 * TODO: allow for tagging members
 * TODO: allow for visibility changes
 */
public class Journal {
	public static int numJournals = 0;
	
	private Alter alter;
	private List<JournalEntry> entries;
	private boolean archived;
	private boolean deleted;
	private int id;
	private int currentSearchIndex = -1;
	private int numDeletedentries = 0;
	private BinarySearch<LocalDateTime> timeSearcher;
	private BinarySearch<Integer> idSearcher;
	
	public Journal() {
		this(null, Journal.numJournals++);
	}
	
	/**
	 * Creates a blank journal for the given alter
	 * @param alter the alter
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
	
	// TODO: maybe keep entries for this/entries in Chat in memory until server restart?
	// don't think so, frontend should confirm deletion
	/**
	 * Marks this chat as deleted, and deletes all associated entries. Cannot be undone.
	 * Deleting all entries also deletes all attachments.
	 */
	public void delete() {
		this.deleted = true;
		for (JournalEntry entry : this.entries) {
			entry.delete();
		}
		this.numDeletedentries = entries.size();
		this.entries = new ArrayList<JournalEntry>();
	}
	
	public Alter getAlter() {
		return alter;
	}
	
	public int makeEntry(String message) {
		return this.makeEntry(message, null);
	}

	/**
	 * Registers a new entry in this journal, containing a list of attachments and a message
	 * @param message the new entry's contents
	 * @param attachmentPaths a list of attachments, if any
	 * @returns the ID of the new message, or -1 if the journal is archived/deleted
	 */
	public int makeEntry(String message, List<String> attachmentPaths) {
		if (this.isArchived() ||  this.isDeleted()) {
			return -1;
		}
		JournalEntry newEntry = new JournalEntry(this.alter, message, this.numDeletedentries + entries.size());
		this.entries.addLast(newEntry);
		newEntry.index = this.entries.size() - 1;
		return newEntry.id;
	}
	
	private Integer getEntryID(JournalEntry entry) {
		return (Integer)entry.id;
	}
	
	private LocalDateTime getEntryTimestamp(JournalEntry entry) {
		return entry.timestamp;
	}


	/**
	 * Deletes a message from this journal
	 * @param entry the entry to delete
	 * @returns true if successful, false if the chat is archived
	 */
	public boolean deleteEntry(JournalEntry entry) {
		// if the entry cant exist or is already deleted, do nothing
		if (entry == null || entry.isDeleted() || entry.index < 0 || entry.index >= this.entries.size()) {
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
	 * Deletes a message from the chat
	 * @param entryID the ID of the entry to delete
	 * @returns true if successful, false if the chat is archived/deleted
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
		this.numDeletedentries++;
		// let the user know we're chill
		return true;
	}
	
	public JournalEntry getEntryByID(int id) {
		int index = this.idSearcher.search(this.entries, id, this::getEntryID);
		if (index < 0 || index >= this.entries.size()) {
			return null;
		}
		return this.entries.get(index);
	}

	/**
	 * 
	 * @return
	 */
	public Iterable<JournalEntry> getAllEntriesIterable() {
		if (this.isDeleted()) {
			return null;
		}
		return entries;
	}
	
	public List<JournalEntry> getAllEntries() {
		if (this.isDeleted()) {
			return null;
		}
		return entries;
	}
	
	public JournalEntry entryAfter(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted() || entry == null || entry.index + 1 >= this.entries.size()) {
			return null;
		}
		return this.entries.get(entry.index + 1);
	}
	
	public JournalEntry entryBefore(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted() || entry == null || entry.index - 1 < 0) {
			return null;
		}
		return this.entries.get(entry.index - 1);
	}

	public List<JournalEntry> getEntriesAfter(LocalDateTime after, int num) {
		// if there are no entries or the caller doesnt want entries for some reason
		// or this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<JournalEntry>();
		}
		if (!this.entries.getFirst().timestamp.isBefore(after)) {
//			System.out.println("branch1");
//			return this.entries.subList(Math.max(0, this.entries.size() - num), this.entries.size()).reversed();
//			return this.entries.subList(Math.max(this.entries.size() - num, 0), this.entries.size()).reversed();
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
//		System.out.println("branch2");
		int fromIndex = Math.max(this.entries.size() - num, lastIndexBefore + 1);
		// return the list of matches
		return this.entries.subList(fromIndex, this.entries.size()).reversed();
	}

	/**
	 * Gets a `num` entries before a given timestamp
	 * @param before timestamp to get entries before
	 * @param num number of entries to get
	 * @return a List of entries, or null if any of the following apply: num is less than zero / there are no entries in this journal / some other edge case idk fhade
	 */
	public List<JournalEntry> getEntriesBefore(LocalDateTime before, int num) {
		// if there are no entries or the caller doesnt want entries for some reason
		// or this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<JournalEntry>();
		}
		if (!this.entries.getLast().timestamp.isAfter(before)) {
//			System.out.println("branch1");
			// Math.min(num, this.entries.size())
			return this.entries.subList(Math.max(this.entries.size() - num, 0), this.entries.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.entries, before, this::getEntryTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.entries.size()) {
			return new ArrayList<JournalEntry>();
		}
		while (lastIndexBefore > 0 && !this.entries.get(lastIndexBefore).timestamp.isBefore(before)) {
//			System.out.println("iter");
			lastIndexBefore--;
		}
		// return the list of matches
        int clampedEnd = Math.min(lastIndexBefore, this.entries.size() - 1);
        int toIndex = clampedEnd + 1; // exclusive end, so clampedEnd is included
        int fromIndex = Math.max(0, toIndex - num);

//		System.out.println("branch2");
		return this.entries.subList(fromIndex, toIndex).reversed();
	}
	
	/**
	 * Gets the latest entries in this chat.
	 * Theoretical O(logn + O(num)) runtime unfortunately
	 * @param num number of entries to get
	 * @return a List<JournalEntry> that can be empty, or null if num <= 0 or if this chat is deleted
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
		// essentially, max index - num message desired
		int fromIndex = this.entries.size() - Math.min(num, this.entries.size() - 1) - 1;
		return this.entries.subList(fromIndex, this.entries.size()).reversed();
	}
	
	public List<JournalEntry> search(String content) {
		return this.search(content, 10);
	}

	public List<JournalEntry> search(String content, int num) {
		if (this.isDeleted() || content == null) {
			return null;
		}
		if (entries.isEmpty()) {
			return new ArrayList<JournalEntry>();
		}
		content = content.toLowerCase();
		this.currentSearchIndex = 0;
		List<JournalEntry> matches = new ArrayList<JournalEntry>();
		for (JournalEntry entry : entries) {
			if (entry.getContent().toLowerCase().contains(content)) {
				matches.addLast(entry);
				if (matches.size() >= num) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches.reversed();
	}
	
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
