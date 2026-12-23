package core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import data.ChatMessage;
import edu.ncsu.csc316.dsa.list.positional.PositionalList;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.Map.Entry;
import edu.ncsu.csc316.dsa.map.search_tree.BinarySearchTreeMap;
import edu.ncsu.csc316.dsa.map.search_tree.RedBlackTreeMap;
import edu.ncsu.csc316.dsa.Position;
import edu.ncsu.csc316.dsa.list.positional.PositionalLinkedList;

/**
 * Class for keeping track of a chat between two (currently, planning for more) alters
 */
public class Chat {
	private Alter alter1;
	private Alter alter2;
	private BinarySearchTreeMap<Integer, ChatMessage> messages;
	private BinarySearchTreeMap<TimeButComparable, ChatMessage> messageTimes;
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
			return this.getTimestamp().compareTo(other.getTimestamp());
		}
		
		@Override
		public boolean equals(Object other) {
			if (!(other instanceof TimeButComparable)) {
				return false;
			}
			return ((TimeButComparable)other).getTimestamp().equals(this.getTimestamp());
		}
		
	}
	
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
		this.messages = new RedBlackTreeMap<Integer, ChatMessage>();
		this.messageTimes = new RedBlackTreeMap<TimeButComparable, ChatMessage>();
		for (ChatMessage message : initialMessages) {
			this.messages.put(message.getId(), message);
			// i hate this
			// why, java
			// your LocalDateTimes have compareTo but are not Comparable
			this.messageTimes.put(new TimeButComparable(message.getTimestamp()), message);
		}
		this.archived = archived;
		this.deleted = false;
		this.id = id;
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
		for (ChatMessage message : this.messages.values()) {
			message.delete();
		}
		this.numDeletedMessages = messages.size();
		this.messages = new RedBlackTreeMap<Integer, ChatMessage>();
		this.messageTimes = new RedBlackTreeMap<TimeButComparable, ChatMessage>();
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
	 * @returns true if successful, false if the alter is not in the chat OR the chat is archived
	 */
	public boolean sendMessage(Alter from, String message, List<String> attachmentPaths) {
		if (!(from.equals(alter2)) && !(from.equals(alter1))) {
			return false;
		}
		if (this.isArchived()) {
			return false;
		}
		ChatMessage newMessage = new ChatMessage(from, LocalDateTime.now(), messages.size() + this.numDeletedMessages, message, attachmentPaths);
		this.messages.put(newMessage.getId(), newMessage);
		this.messageTimes.put(new TimeButComparable(newMessage.getTimestamp()), newMessage);
		return true;
	}

	/**
	 * Deletes a message from the chat
	 * @param message the message to delete
	 * @returns true if successful, false if the alter this message was sent by is not in the chat OR the chat is archived
	 */
	public boolean deleteMessage(ChatMessage message) {
		return this.deleteMessage(message.getId());
	}

	/**
	 * Deletes a message from the chat
	 * @param messageID the ID of the message to delete
	 * @returns true if successful, false if the alter this message was sent by is not in the chat OR the chat is archived
	 */
	public boolean deleteMessage(int messageID) {
		// if the message id cannot exist or this chat is archived, do nothing
		if (messageID < 0 || this.isArchived()) {
			return false;
		}
		// get the position of the message in question
		ChatMessage message = this.messages.get(messageID);
		// if the message doesnt exist or is already deleted, do nothing
		if (message == null || message.isDeleted()) {
			return false;
		}
		this.messages.remove(messageID);
		// TODO: test this works
		this.messageTimes.remove(new TimeButComparable(message.getTimestamp()));
		// delete the message (deletes all attachments as well)
		message.delete();
		// scuffed i hate this
		this.numDeletedMessages++;
		// let the user know we're chill
		return true;
	}

	/**
	 * 
	 * @return
	 */
	public Iterable<ChatMessage> getMessages() {
		return messages.values();
	}
	
	public ChatMessage messageAfter(ChatMessage message) {
		if (messages.isEmpty()) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> position = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(message.getTimestamp()));
		if (position == null || position.getElement() == null) {
			return null;
		}
		return messageTimes.inorderSuccessor(position).getElement().getValue();
	}
	
	public ChatMessage messageBefore(ChatMessage message) {
		if (messages.isEmpty()) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> position = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(message.getTimestamp()));
		if (position == null || position.getElement() == null) {
			return null;
		}
		return messageTimes.inorderPredecessor(position).getElement().getValue();
	}

	public List<ChatMessage> getMessagesAfter(LocalDateTime after, int num) {
//		Position<Entry<LocalDateTime, ChatMessage>> position = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(before))
		if (id < 0 || id >= messages.size()) {
			return null;
		}
		return null;
	}

	// TODO: test this lmao
	/**
	 * Gets a `num` messages before a given timestamp. Please test this extensively
	 * @param before timestamp to get messages before
	 * @param num number of messages to get
	 * @return a List of messages, or null if any of the following apply: num is less than zero / there are no messages in this chat / some other edge case idk fhade
	 */
	public List<ChatMessage> getMessagesBefore(LocalDateTime before, int num) {
		if (num < 0 || messages.isEmpty()) {
			return null;
		}
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		Position<Entry<TimeButComparable, ChatMessage>> prevPosition = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(before));
		Position<Entry<TimeButComparable, ChatMessage>> cursor = prevPosition;
		if (prevPosition == null) {
			System.out.println("EEP BEEP BEEP BEEP");
			return null;
		}
		System.out.print("looked up, and found: ");
		System.out.println("message with data [" + (prevPosition == null ? null : prevPosition.getElement()) + "]");
		if (prevPosition.getElement() != null && prevPosition.getElement().getValue().getTimestamp().isBefore(before)) {
			matches.addLast(prevPosition.getElement().getValue());
		}
		while (matches.size() < num && cursor != null) {
			Position<Entry<TimeButComparable, ChatMessage>> messageToAdd = messageTimes.inorderPredecessor(cursor);
			//  || messageToAdd.getElement().getValue().getId() == prevPosition.getElement().getValue().getId()
			if (messageToAdd == null) {
				System.out.println("would add null");
				return matches;
			}
			if (messageToAdd.getElement() != null) {
				matches.addLast(messageToAdd.getElement().getValue());
			}
//			prevPosition = messageToAdd;
			cursor = messageToAdd;
		}
		return matches;
	}

	// TODO: potential issue with timestamps and timezone stuff
	// could also theoretically have multiple exactly the same timestamps but \_(._.)_/
	// make sure to use server time for everything lol
	private int messageAfterSearchHelper(LocalDateTime after) {
		if (messages == null || after == null || messages.isEmpty()) {
			return -1;
		}

		int low = 0;
		int high = messages.size() - 1;
		int result = -1;

		while (low <= high) {
			int mid = low + (high - low) / 2;
			LocalDateTime timestamp = messages.get(mid).getTimestamp();

			if (timestamp.isEqual(after)) {
				return mid;
			}
			if (timestamp.isAfter(after)) {
				result = mid;
				high = mid - 1;
			} else {
				low = mid + 1;
			}
		}

		return result;
	}
	
	private void checkIndex(int index) {
		if (index < 0 || index >= messages.size()) {
			throw new IndexOutOfBoundsException();
		}
	}
	
//	public List<ChatMessage> getLatestMessages(int num) {
//		checkIndex(num);
//		return messages.subList(num - 1, messages.size() - 1);
//	}
//	
//	public List<ChatMessage> getMessages(int low, int high) {
//		checkIndex(low);
//		checkIndex(high);
//		return messages.subList(low, high);
//	}

	// search first 10, or none
//	public List<ChatMessage> getMessages(Alter sender) {
//		if (messages.isEmpty()) {
//			return null;
//		}
//		this.currentSearchIndex = 0;
//		List<ChatMessage> matches = new ArrayList<ChatMessage>();
//		for (ChatMessage message : messages) {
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
//	public List<ChatMessage> search(String content) {
//		if (messages.isEmpty()) {
//			return null;
//		}
//		this.currentSearchIndex = 0;
//		List<ChatMessage> matches = new ArrayList<ChatMessage>();
//		for (ChatMessage message : messages) {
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
	
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Chat)) {
			return false;
		}
		return ((Chat)o).getID() == this.getID();
	}
}
