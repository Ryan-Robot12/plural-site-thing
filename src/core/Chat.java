package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import data.ChatMessage;

import util.BinarySearch;

/**
 * Class for keeping track of a chat between two (currently, planning for more) alters
 */
public class Chat {
	/**
	 * First alter
	 */
	private Alter alter1;
	/**
	 * Second alter
	 */
	private Alter alter2;
	/**
	 * List of messages sent in this chat
	 */
	private List<ChatMessage> messages;
	/**
	 * Flag for marking this chat as archived
	 */
	private boolean archived;
	/**
	 * Flag for marking this chat as deleted
	 */
	private boolean deleted;
	/**
	 * ID of this chat
	 */
	private int id;
	// not yet implemented, would be used for search pagination
//	private int currentSearchIndex = -1;
	/**
	 * Number of deleted messages, used for creating new messages with the correct ID
	 */
	private int numDeletedMessages = 0;
	/**
	 * Helper to search by time
	 */
	private BinarySearch<LocalDateTime> timeSearcher;
	/**
	 * Helper to search by message ID
	 */
	private BinarySearch<Integer> idSearcher;
	
	// this path is for new chats
	/**
	 * Creates a blank chat between two given alters
	 * @param alter1 the first alter
	 * @param alter2 the second alter
	 * @param id ID of this chat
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
		// recalc ids when reloading or coming from a cold start
		int idCounter = 0;
		// for each initial message
		for (ChatMessage message : initialMessages) {
			// only add if it is a message sent by the alters in the chat
			if (message.getSender().equals(alter1) || message.getSender().equals(alter2)) {
				// add message to list
				this.messages.addLast(message);
				// update index in array
				this.messages.getLast().index = idCounter;
				// update message id
				this.messages.getLast().setId(idCounter);
				// increment counter
				idCounter++;
			}
		}
		this.archived = archived;
		this.deleted = false;
		this.id = id;
		this.timeSearcher = new BinarySearch<LocalDateTime>(Comparator.naturalOrder());
		this.idSearcher = new BinarySearch<Integer>(Comparator.naturalOrder());
	}
	
	/**
	 * Gets the ID of this chat
	 * @return ID of this chat
	 */
	public int getID() {
		return this.id;
	}

	/**
	 * Checks if this chat has been marked as archived
	 * @return True if it has
	 */
	public boolean isArchived() {
		return this.archived;
	}

	/**
	 * Checks if this chat has been marked as deleted
	 * @return True if it has
	 */
	public boolean isDeleted() {
		return this.deleted;
	}
	
	/**
	 * Marks this chat as archived
	 */
	public void archive() {
		this.archived = true;
	}
	
	/**
	 * Marks this chat as unarchived
	 */
	public void unarchive() {
		this.archived = false;
	}
	
	/**
	 * Marks this chat as deleted, and deletes all associated messages. Cannot be undone.
	 * Deleting all messages also deletes all attachments.
	 */
	public void delete() {
		// if we're already deleted, do nothing
		if (this.isDeleted()) {
			return;
		}
		this.deleted = true;
		// delete each message and their attachments
		for (ChatMessage message : this.messages) {
			message.delete();
		}
		// update numDeletedMessages
		this.numDeletedMessages += messages.size();
		// clear array
		this.messages = new ArrayList<ChatMessage>();
	}
	
	/**
	 * Gets the first alter in this chat
	 * @return Alter object
	 */
	public Alter getFirstAlter() {
		return alter1;
	}
	
	/**
	 * Gets the second alter in this chat
	 * @return Alter object
	 */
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
	
	/**
	 * Helper method make my scuffed binary search code work
	 * @param m message to get the ID of
	 * @return ID of the message
	 */
	private Integer getMessageID(ChatMessage m) {
		return (Integer)m.getId();
	}

	/**
	 * Helper method make my scuffed binary search code work
	 * @param m message to get the timestamp of
	 * @return timestamp of the message
	 */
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
	
	/**
	 * Gets a message by its ID
	 * @param id ID of the message
	 * @return ChatMessage with the given ID, or null
	 */
	public ChatMessage getMessageById(int id) {
		if (id < 0) {
			return null;
		}
		int index = this.idSearcher.search(this.messages, id, this::getMessageID);
		// because of how java processes OR, if the index is out of range of the messages list
		// it still won't reach .get(index)
		if (index < 0 || index >= this.messages.size() || this.messages.get(index).getId() != id) {
			return null;
		}
		return this.messages.get(index);
	}

	/**
	 * Gets an iterable object over all of the chat messages in this chat in order of most recent -> latest
	 * @return Iterable<ChatMessage>, or null if this chat has been deleted
	 */
	public Iterable<ChatMessage> iterableMessages() {
		if (this.isDeleted()) {
			return null;
		}
		return messages.reversed();
	}

	/**
	 * Gets the list of chat messages in this chat in order of most recent -> latest
	 * @return List<ChatMessage>, or null if this chat has been deleted
	 */
	public List<ChatMessage> getMessages() {
		if (this.isDeleted()) {
			return null;
		}
		return messages.reversed();
	}
	
	/**
	 * Gets the message after the given message
	 * @param message message to get the next message for
	 * @return the next ChatMessage, or null if:
	 * there are no messages, 
	 * this chat is deleted, 
	 * message is null, 
	 * there are no more messages
	 */
	public ChatMessage messageAfter(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted() || message == null || message.index + 1>= this.messages.size()) {
			return null;
		}
		return this.messages.get(message.index + 1);
	}
	
	/**
	 * Gets the message before the given message
	 * @param message message to get the previous message for
	 * @return the next ChatMessage, or null if:
	 * there are no messages, 
	 * this chat is deleted, 
	 * message is null, 
	 * the given message is the first
	 */
	public ChatMessage messageBefore(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted() || message == null || message.index - 1 < 0) {
			return null;
		}
		return this.messages.get(message.index - 1);
	}

	/**
	 * Gets the messages after a given timestamp.
	 * @param after Timestamp to get all messages after
	 * @param num number of messages to get. Must be > 0, otherwise empty list
	 * @return ArrayList<ChatMessage> of max length num, sorted most recent -> oldest. Will be empty if:
	 * this chat is empty,
	 * num <= 0,
	 * this chat has been deleted
	 */
	public List<ChatMessage> getMessagesAfter(LocalDateTime after, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || this.messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<ChatMessage>();
		}
		if (!this.messages.getFirst().getTimestamp().isBefore(after)) {
			return this.messages.subList(Math.max(0, this.messages.size() - num), this.messages.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.messages, after, this::getMessageTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.messages.size()) {
			return new ArrayList<ChatMessage>();
		}
		int fromIndex = Math.max(this.messages.size() - num, lastIndexBefore + 1);
		// return the list of matches
		return this.messages.subList(fromIndex, this.messages.size()).reversed();
	}

	/**
	 * Gets a `num` messages before a given timestamp.
	 * @param before timestamp to get messages before
	 * @param num number of messages to get
	 * @return ArrayList<ChatMessage> of max length num, sorted most recent -> oldest. Will be empty if:
	 * this chat is empty,
	 * num <= 0,
	 * this chat has been deleted
 	 */
	public List<ChatMessage> getMessagesBefore(LocalDateTime before, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return new ArrayList<ChatMessage>();
		}
		if (!this.messages.getLast().getTimestamp().isAfter(before)) {
			return this.messages.subList(Math.max(this.messages.size() - num, 0), this.messages.size()).reversed();
		}
		int lastIndexBefore = this.timeSearcher.search(this.messages, before, this::getMessageTimestamp);
		if (lastIndexBefore < 0 || lastIndexBefore + 1 >= this.messages.size()) {
			return new ArrayList<ChatMessage>();
		}
		while (lastIndexBefore > 0 && !this.messages.get(lastIndexBefore).getTimestamp().isBefore(before)) {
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
	 * @return a List<ChatMessages> that can be empty, or null if num <= 0 or if this chat is deleted. 
	 * List is sorted most recent -> oldest
	 */
	public List<ChatMessage> getLatestMessages(int num) {
		// validate number of messages
		if (this.isDeleted() || num <= 0) {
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

	/**
	 * Gets the latest messages in this chat from the given alter.
	 * @param sender the alter to retrieve messages for
	 * @param maxNum number of messages to get
	 * @return a List<ChatMessages> that can be empty, or null if num <= 0 or if this chat is deleted.
	 * List is sorted most recent -> oldest
	 */
	public List<ChatMessage> getMessages(Alter sender, int maxNum) {
		if (this.isDeleted() || maxNum <= 0) {
			return null;
		}
		// can we save ourselves some work
		if (messages.isEmpty()) {
			return new ArrayList<ChatMessage>();
		}
//		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.reversed()) {
			if (message.getSender().equals(sender)) {
				matches.addLast(message);
				if (matches.size() >= maxNum) {
					return matches;
				}
			}
//			this.currentSearchIndex++;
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

	/**
	 * Gets the latest messages in this chat that contain the given characters.
	 * @param content the content to search for
	 * @param maxNum number of messages to get
	 * @return a List<ChatMessages> that can be empty, or null if num <= 0 or if this chat is deleted.
	 * List is sorted most recent -> oldest
	 */
	public List<ChatMessage> search(String content, int maxNum) {
		if (this.isDeleted() || content == null) {
			return null;
		}
		if (messages.isEmpty()) {
			return new ArrayList<ChatMessage>();
		}
		content = content.toLowerCase();
//		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.reversed()) {
			if (message.getContent().toLowerCase().contains(content)) {
				matches.addLast(message);
				if (matches.size() >= maxNum) {
					return matches;
				}
			}
//			this.currentSearchIndex++;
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
	
	/**
	 * Gets the number of messages sent in this chat
	 * @return number of messages in this chat
	 */
	public int numMessages() {
		return this.messages.size();
	}
	
	/**
	 * Checks if this chat has no messages in it
	 * @return True if numMessages() == 0
	 */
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
