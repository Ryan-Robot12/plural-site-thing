package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import data.JournalEntry;
import edu.ncsu.csc316.dsa.map.Map.Entry;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;
import edu.ncsu.csc316.dsa.map.search_tree.RedBlackTreeMap;
import edu.ncsu.csc316.dsa.Position;

/**
 * Class for keeping track of a journal of an alter
 */
public class Journal {
	public static int numJournals = 0;
	
	private Alter alter;
	private BinarySearchTreeMap<Integer, JournalEntry> entries;
	private BinarySearchTreeMap<TimeButComparable, JournalEntry> entryTimes;
	private boolean archived;
	private boolean deleted;
	private int id;
	private int currentSearchIndex = -1;
	private int numDeletedMessages = 0;
	
	// i hate you. why
	private class TimeButComparable implements Comparable<TimeButComparable> {
		private LocalDateTime timestamp;
		
		public TimeButComparable(LocalDateTime timestamp) {
			this.timestamp = timestamp;
		}
		
		public LocalDateTime getTimestamp() {
			return this.timestamp;
		}
		
		@Override
		public int compareTo(TimeButComparable other) {
			return this.timestamp.compareTo(other.getTimestamp());
		}
		
		@Override
		public boolean equals(Object other) {
			if (!(other instanceof TimeButComparable)) {
				return false;
			}
			return ((TimeButComparable)other).timestamp.equals(this.timestamp);
		}
		
	}
	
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
		this.entries = new RedBlackTreeMap<Integer, JournalEntry>();
		this.entryTimes = new RedBlackTreeMap<TimeButComparable, JournalEntry>();
		for (JournalEntry entry : initialEntries) {
			if (!entry.alter.equals(alter)) {
//				System.out.println("WARNING: skipping messages not from this alter");
				continue;
			}
			this.entries.put(entry.id, entry);
			// i hate this
			// why, java
			// your LocalDateTimes have compareTo but are not Comparable
			this.entryTimes.put(new TimeButComparable(entry.timestamp), entry);
		}
		this.archived = archived;
		this.deleted = false;
		this.id = id;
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
	 * Marks this chat as deleted, and deletes all associated messages. Cannot be undone.
	 * Deleting all messages also deletes all attachments.
	 */
	public void delete() {
		this.deleted = true;
		for (JournalEntry entry : this.entries.values()) {
			entry.delete();
		}
		this.numDeletedMessages = entries.size();
		this.entries = new RedBlackTreeMap<Integer, JournalEntry>();
		this.entryTimes = new RedBlackTreeMap<TimeButComparable, JournalEntry>();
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
		JournalEntry newMessage = new JournalEntry(this.alter, message, this.numDeletedMessages + entries.size());
		this.entries.put(newMessage.id, newMessage);
		this.entryTimes.put(new TimeButComparable(newMessage.timestamp), newMessage);
		return newMessage.id;
	}

	/**
	 * Deletes a message from this journal
	 * @param entry the entry to delete
	 * @returns true if successful, false if the chat is archived
	 */
	public boolean deleteEntry(JournalEntry entry) {
		// if the message doesnt exist or is already deleted, do nothing
		if (entry == null || entry.isDeleted()) {
			return false;
		}
		// remove it from the map
		this.entries.remove(entry.id);
		// TODO: test this works
		this.entryTimes.remove(new TimeButComparable(entry.timestamp));
		// delete the message (deletes all attachments as well)
		entry.delete();
		// scuffed i hate this
		this.numDeletedMessages++;
		// let the user know we're chill
		return true;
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
		return this.deleteEntry(entries.get(entryID));
	}
	
	public JournalEntry getEntryByID(int id) {
		return this.entries.get(id);
	}

	/**
	 * 
	 * @return
	 */
	public Iterable<JournalEntry> getAllEntries() {
		if (this.isDeleted()) {
			return null;
		}
		return entries.values();
	}
	
	public JournalEntry entryAfter(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted() || entry == null) {
			return null;
		}
		Position<Entry<TimeButComparable, JournalEntry>> position = entryTimes.lookUp(entryTimes.root(), new TimeButComparable(entry.timestamp));
		if (position == null || position.getElement() == null) {
			return null;
		}
		Position<Entry<TimeButComparable, JournalEntry>> successor = entryTimes.inorderSuccessor(position);
		return (successor == null || successor.getElement() == null) ? null : successor.getElement().getValue();
	}
	
	public JournalEntry entryBefore(JournalEntry entry) {
		if (entries.isEmpty() || this.isDeleted()) {
			return null;
		}
		Position<Entry<TimeButComparable, JournalEntry>> position = entryTimes.lookUp(entryTimes.root(), new TimeButComparable(entry.timestamp));
		if (position == null || position.getElement() == null) {
			return null;
		}
		Position<Entry<TimeButComparable, JournalEntry>> predecessor = entryTimes.inorderPredecessor(position);
		return (predecessor == null || predecessor.getElement() == null) ? null : predecessor.getElement().getValue();
	}

	public List<JournalEntry> getEntriesAfter(LocalDateTime after, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return null;
		}
		// list of matches
		List<JournalEntry> matches = new ArrayList<JournalEntry>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, JournalEntry>> cursor = entryTimes.lookUp(entryTimes.root(), new TimeButComparable(after));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is after the requested timestamp
		if (cursor.getElement() != null && !cursor.getElement().getValue().timestamp.isBefore(after)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages after the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, JournalEntry>> entryToAdd = entryTimes.inorderSuccessor(cursor);
			// if its null, there are no more messages
			if (entryToAdd == null) {
				// and we can duck out
				return matches.reversed();
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (entryToAdd.getElement() != null && !entryToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(entryToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = entryToAdd;
		}
		// return the list of matches
		return matches.reversed();
	}

	/**
	 * Gets a `num` entries before a given timestamp
	 * @param before timestamp to get entries before
	 * @param num number of entries to get
	 * @return a List of entries, or null if any of the following apply: num is less than zero / there are no entries in this journal / some other edge case idk fhade
	 */
	public List<JournalEntry> getEntriesBefore(LocalDateTime before, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or if this chat is deleted
		if (num <= 0 || entries.isEmpty() || this.isDeleted()) {
			// do nothing
			return null;
		}
		// list of matches
		List<JournalEntry> matches = new ArrayList<JournalEntry>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, JournalEntry>> cursor = entryTimes.lookUp(entryTimes.root(), new TimeButComparable(before));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is before the requested timestamp
		if (cursor.getElement() != null && !cursor.getElement().getValue().timestamp.isAfter(before)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages before the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, JournalEntry>> entryToAdd = entryTimes.inorderPredecessor(cursor);
			// if its null, there are no more messages
			if (entryToAdd == null) {
				// and we can duck out
				return matches;
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (entryToAdd.getElement() != null && !entryToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(entryToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = entryToAdd;
		}
		// return the list of matches
		return matches;
	}
	
	/**
	 * Gets the latest entries in this chat.
	 * Theoretical O(logn + O(num)) runtime unfortunately
	 * @param num number of entries to get
	 * @return a List<JournalEntry> that can be empty, or null if num <= 0 or if this chat is deleted
	 */
	public List<JournalEntry> getLatestEntries(int num) {
		// validate number of messages
		if (num <= 0 || this.isDeleted()) {
			return null;
		}
		// can we save ourselves some work
		if (entries.isEmpty()) {
			return null;
		}
		// make our list of messages
		List<JournalEntry> matches = new ArrayList<JournalEntry>();
		// find the latest message in the tree
		Position<Entry<Integer, JournalEntry>> cursor = entries.treeMax(entries.root());
		// this loop breaks when either:
		// we have enough matches, or
		// there are no more messages
		while (matches.size() < num && cursor != null) {
//			System.out.println("checking: " + cursor.getElement());
			// we love debugging
			if (cursor.getElement() != null && cursor.getElement().getValue().isDeleted()) {
				System.out.println("BEEP BEEP DELETED ENTRY STILL IN MAP!!!");
				System.out.println(cursor.getElement().getValue());
			}
			// if the current element is not a sentinel node and has not been deleted (if its deleted it shouldnt be here, but shhh)
			if (cursor.getElement() != null && !cursor.getElement().getValue().isDeleted()) {
//				System.out.println("adding element: " + cursor.getElement().getValue());
				// add it to the list
				matches.addLast(cursor.getElement().getValue());
			}
			// find the previous message
			cursor = entries.inorderPredecessor(cursor);
		}
		// return the list
		return matches;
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
		for (JournalEntry entry : entries.values()) {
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
