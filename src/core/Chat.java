package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import data.ChatMessage;
import data.ChatMessage;
import data.ChatMessage;
import data.TimeButComparable;
import edu.ncsu.csc316.dsa.list.positional.PositionalList;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.Map.Entry;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;
import edu.ncsu.csc316.dsa.map.search_tree.RedBlackTreeMap;
import util.BinarySearch;
import edu.ncsu.csc316.dsa.Position;
import edu.ncsu.csc316.dsa.list.positional.PositionalLinkedList;

/**
 * Class for keeping track of a chat between two (currently, planning for more) alters
 * TODO: switch to ArrayList
 */
public class Chat {
	private Alter alter1;
	private Alter alter2;
	private List<ChatMessage> messages;
//	private BinarySearchTreeMap<Integer, ChatMessage> messages;
//	private BinarySearchTreeMap<TimeButComparable, ChatMessage> messageTimes;
	private boolean archived;
	private boolean deleted;
	private int id;
	private int currentSearchIndex = -1;
	private int numDeletedMessages = 0;
	private boolean reversed = false;
	private BinarySearch<LocalDateTime> timeSearcher;
	private BinarySearch<Integer> idSearcher;
	
	// TODO: add support for multiple alters

	// this path is for new chats
	/**
	 * Creates a blank chat between two given alters
	 * @param alter1 the first alter
	 * @param alter2 the second alter
	 */
	public Chat(Alter alter1, Alter alter2, int id) {
		this(alter1, alter2, new ArrayList<ChatMessage>(), false, id);
	}

	// old chats
	/**
	 * Creates a blank chat between two given alters
	 * @param alter1 the first alter
	 * @param alter2 the second alter
	 * @param initialMessages a list of initial messages
	 * @param archived if this chat was archived
	 * @param id the ID of this chat
	 */
	public Chat(Alter alter1, Alter alter2, List<ChatMessage> initialMessages, boolean archived, int id) {
		if (alter1.equals(alter2)) {
			throw new IllegalArgumentException("Alter 1 cannot be the same as alter 2");
		}
		this.alter1 = alter1;
		this.alter2 = alter2;
		this.messages = new ArrayList<ChatMessage>();
		for (ChatMessage message : initialMessages) {
			// only add if it is a message sent by the alters in the chat
			if (message.getSender().equals(alter1) || message.getSender().equals(alter2)) {
				this.messages.addLast(message);
			}
		}
		this.archived = archived;
		this.deleted = false;
		this.id = id;
		this.timeSearcher = new BinarySearch<LocalDateTime>(Comparator.naturalOrder());
		this.idSearcher = new BinarySearch<Integer>(Comparator.naturalOrder());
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
		if (this.isDeleted()) {
			return;
		}
		this.deleted = true;
		for (ChatMessage message : this.messages) {
			message.delete();
		}
		this.numDeletedMessages = messages.size();
		this.messages = new ArrayList<ChatMessage>();
	}
	
	public Alter getFirstAlter() {
		return alter1;
	}
	
	public Alter getSecondAlter() {
		return alter2;
	}

	/**
	 * Registers a message as sent from an alter, containing a list of attachments and a message
	 * @param from the alter that sent it
	 * @param message the message sent
	 * @param attachmentPaths a list of attachments, if any
	 * @returns the ID of the new message, or -1 if the chat is archived/deleted, or -2 if the from alter is not in this chat
	 */
	public int sendMessage(Alter from, String message, List<String> attachmentPaths) {
		if (this.isArchived() ||  this.isDeleted()) {
			return -1;
		}
		if (!(from.equals(alter2)) && !(from.equals(alter1))) {
			return -2;
		}
		ChatMessage newMessage = new ChatMessage(from, LocalDateTime.now(), messages.size() + this.numDeletedMessages, message, attachmentPaths);
		this.messages.addLast(newMessage);
		newMessage.index = this.messages.size() - 1;
		return newMessage.getId();
	}

	/**
	 * Deletes a message from the chat
	 * @param message the message to delete
	 * @returns true if successful, false if the alter this message was sent by is not in the chat OR the chat is archived
	 */
	public boolean deleteMessage(ChatMessage message) {
		// if the message cant exist or is already deleted, do nothing
		if (message == null || message.isDeleted() || message.index < 0 || message.index >= this.messages.size()) {
			return false;
		}
		int index = message.index;
		// get the entry at the supposed index
		ChatMessage toDelete = this.messages.get(index);
		// if the id does not match what is at the index of the entry
		if (toDelete.getId() != message.getId()) {
			// maybe it got messed up, try another way lmao
			return this.deleteMessage(message.getId());
		} else {
			// if the IDs do match
			// remove the entry
			this.messages.remove(index);
			// update indices for the other messages
			for (int i = index; i < this.messages.size(); i++) {
				this.messages.get(i).index--;
			}
			// let the user know we're chill
			return true;
		}
	}
	
	private Integer getMessageID(ChatMessage m) {
		return (Integer)m.getId();
	}
	
	private LocalDateTime getMessageTimestamp(ChatMessage m) {
		return m.getTimestamp();
	}

	/**
	 * Deletes a message from the chat
	 * @param messageID the ID of the message to delete
	 * @returns true if successful, false if the alter this message was sent by is not in the chat OR the chat is archived/deleted
	 */
	public boolean deleteMessage(int messageID) {
		// if the message id cannot exist or this chat is archived, do nothing
		if (messageID < 0 || this.isArchived() || this.isDeleted()) {
			return false;
		}
		int index = this.idSearcher.search(this.messages, messageID, this::getMessageID);
		if (index < 0 || index >= this.messages.size()) {
			return false;
		}
		ChatMessage toDelete = this.messages.get(index);
		// this should not be necessary
		// but i am paranoid
		if (toDelete.getId() != messageID) {
			return false;
		}
		if (toDelete.isDeleted()) {
			return false;
		}
		ChatMessage deleted = this.messages.remove(index);
		for (int i = index; i < this.messages.size(); i++) {
			this.messages.get(i).index--;
		}
		// delete the message (deletes all attachments as well)
		deleted.delete();
		// scuffed i hate this
		this.numDeletedMessages++;
		// let the user know we're chill
		return true;
	}
	
	public ChatMessage getMessageById(int id) {
		if (id < 0) {
			return null;
		}
		int index = this.idSearcher.search(this.messages, id, this::getMessageID);
		if (index < 0 || index >= this.messages.size()) {
			return null;
		}
		return this.messages.get(index);
	}

	/**
	 * 
	 * @return
	 */
	public Iterable<ChatMessage> iterableMessages() {
		if (this.isDeleted()) {
			return null;
		}
		return messages.reversed();
	}
	
	public List<ChatMessage> getMessages() {
		if (this.isDeleted()) {
			return null;
		}
		return messages.reversed();
	}
	
	public ChatMessage messageAfter(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted() || message == null || message.index + 1>= this.messages.size()) {
			return null;
		}
		return this.messages.get(message.index + 1);
	}
	
	public ChatMessage messageBefore(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted() || message == null || message.index - 1 < 0) {
			return null;
		}
		return this.messages.get(message.index - 1);
	}

	public List<ChatMessage> getMessagesAfter(LocalDateTime after, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || this.messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<ChatMessage>();
		}
		if (!this.messages.getFirst().getTimestamp().isBefore(after)) {
//			System.out.println("branch1");
//			return this.messages.subList(Math.max(0, this.messages.size() - num), this.messages.size()).reversed();
//			return this.messages.subList(Math.max(this.messages.size() - num, 0), this.messages.size()).reversed();
			return this.messages.subList(Math.max(0, this.messages.size() - num), this.messages.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.messages, after, this::getMessageTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.messages.size()) {
			return new ArrayList<ChatMessage>();
		}
//		ChatMessage cursor = this.messages.get(lastIndexBefore);
//		while (lastIndexBefore > 0 && cursor != null && cursor.timestamp.isAfter(after)) {
//			cursor = this.entryBefore(cursor);
//			lastIndexBefore--;
//		}
//		System.out.println("branch2");
		int fromIndex = Math.max(this.messages.size() - num, lastIndexBefore + 1);
		// return the list of matches
		return this.messages.subList(fromIndex, this.messages.size()).reversed();
	}

	/**
	 * Gets a `num` messages before a given timestamp. Please test this extensively
	 * @param before timestamp to get messages before
	 * @param num number of messages to get
	 * @return a List of messages, or null if any of the following apply: num is less than zero / there are no messages in this chat / some other edge case idk fhade
	 */
	public List<ChatMessage> getMessagesBefore(LocalDateTime before, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<ChatMessage>();
		}
		if (!this.messages.getLast().getTimestamp().isAfter(before)) {
//			System.out.println("branch1");
			// Math.min(num, this.messages.size())
			return this.messages.subList(Math.max(this.messages.size() - num, 0), this.messages.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.messages, before, this::getMessageTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.messages.size()) {
			return new ArrayList<ChatMessage>();
		}
		while (lastIndexBefore > 0 && !this.messages.get(lastIndexBefore).getTimestamp().isBefore(before)) {
//			System.out.println("iter");
			lastIndexBefore--;
		}
		// return the list of matches
        int clampedEnd = Math.min(lastIndexBefore, this.messages.size() - 1);
        int toIndex = clampedEnd + 1; // exclusive end, so clampedEnd is included
        int fromIndex = Math.max(0, toIndex - num);

//		System.out.println("branch2");
		return this.messages.subList(fromIndex, toIndex).reversed();
	}
	
	/**
	 * Gets the latest messages in this chat.
	 * @param num number of messages to get
	 * @return a List<ChatMessages> that can be empty, or null if num <= 0 or if this chat is deleted
	 */
	public List<ChatMessage> getLatestMessages(int num) {
		// validate number of messages
		if (num <= 0 || this.isDeleted()) {
			return null;
		}
		// can we save ourselves some work
		if (messages.isEmpty()) {
			return new ArrayList<ChatMessage>();
		}
		// (max + 1) - (check to not indexerror) - 1
		// essentially, max index - num message desired
		int fromIndex = this.messages.size() - Math.min(num, this.messages.size() - 1) - 1;
		return this.messages.subList(fromIndex, this.messages.size()).reversed();
	}

	// search first 10, or none
	public List<ChatMessage> getMessages(Alter sender, int maxNum) {
		if (messages.isEmpty() || this.isDeleted()) {
			return null;
		}
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.reversed()) {
			if (message.getSender().equals(sender)) {
				matches.addLast(message);
				if (matches.size() >= maxNum) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}

	// search first 10, or none
//	public List<ChatMessage> getMessages(Alter sender, boolean hasSeenFirstPage) {
//		if (messages.isEmpty()) {
//			return null;
//		}
//		List<ChatMessage> matches = new ArrayList<ChatMessage>();
//		for (ChatMessage message : messages.subList(this.currentSearchIndex, messages.size())) {
//			if (message.getSender().equals(sender)) {
//				matches.addLast(message);
//				if (matches.size() >= 10) {
//					return matches;
//				}
//			}
//			this.currentSearchIndex++;
//		}
//		return matches;
//	}
//
	public List<ChatMessage> search(String content, int maxNum) {
		if (this.isDeleted() || content == null) {
			return null;
		}
		if (messages.isEmpty()) {
			return new ArrayList<ChatMessage>();
		}
		content = content.toLowerCase();
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.reversed()) {
			if (message.getContent().toLowerCase().contains(content)) {
				matches.addLast(message);
				if (matches.size() >= maxNum) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}
//
//	public List<ChatMessage> search(String content, boolean hasSeenFirstPage) {
//		if (messages.isEmpty()) {
//			return null;
//		}
//		List<ChatMessage> matches = new ArrayList<ChatMessage>();
//		for (ChatMessage message : messages.subList(currentSearchIndex, messages.size())) {
//			if (message.getContent().contains(content)) {
//				matches.addLast(message);
//				if (matches.size() >= 10) {
//					return matches;
//				}
//			}
//			this.currentSearchIndex++;
//		}
//		return matches;
//	}
	
	public int numMessages() {
		return this.messages.size();
	}
	
	public boolean isEmpty() {
		return this.numMessages() == 0;
	}
	
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Chat)) {
			return false;
		}
		return ((Chat)o).getID() == this.getID();
	}
	
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "<alter1=" + this.getFirstAlter() + ", alter2=" + this.getSecondAlter() + ">";
	}
}
