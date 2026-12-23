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
			if (!message.getSender().equals(alter1) && !message.getSender().equals(alter2)) {
//				System.out.println("WARNING: skipping messages not from either alter");
				continue;
			}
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
		this.messages.put(newMessage.getId(), newMessage);
		this.messageTimes.put(new TimeButComparable(newMessage.getTimestamp()), newMessage);
		return newMessage.getId();
	}

	/**
	 * Deletes a message from the chat
	 * @param message the message to delete
	 * @returns true if successful, false if the alter this message was sent by is not in the chat OR the chat is archived
	 */
	public boolean deleteMessage(ChatMessage message) {
		if (message == null) {
			return false;
		}
		return this.deleteMessage(message.getId());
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
	
	public ChatMessage getMessageById(int id) {
		return this.messages.get(id);
	}

	/**
	 * 
	 * @return
	 */
	public Iterable<ChatMessage> getMessages() {
		if (this.isDeleted()) {
			return null;
		}
		return messages.values();
	}
	
	public ChatMessage messageAfter(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted() || message == null) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> position = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(message.getTimestamp()));
		if (position == null || position.getElement() == null) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> successor = messageTimes.inorderSuccessor(position);
		return (successor == null || successor.getElement() == null) ? null : successor.getElement().getValue();
	}
	
	public ChatMessage messageBefore(ChatMessage message) {
		if (messages.isEmpty() || this.isDeleted()) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> position = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(message.getTimestamp()));
		if (position == null || position.getElement() == null) {
			return null;
		}
		Position<Entry<TimeButComparable, ChatMessage>> predecessor = messageTimes.inorderPredecessor(position);
		return (predecessor == null || predecessor.getElement() == null) ? null : predecessor.getElement().getValue();
	}

	public List<ChatMessage> getMessagesAfter(LocalDateTime after, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or this chat is deleted
		if (num <= 0 || messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return null;
		}
		// list of matches
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, ChatMessage>> cursor = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(after));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is after the requested timestamp
		if (cursor.getElement() != null && cursor.getElement().getValue().getTimestamp().isAfter(after)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages after the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, ChatMessage>> messageToAdd = messageTimes.inorderSuccessor(cursor);
			// if its null, there are no more messages
			if (messageToAdd == null) {
				// and we can duck out
				return matches;
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (messageToAdd.getElement() != null && !messageToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(messageToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = messageToAdd;
		}
		// return the list of matches
		return matches;
	}

	// TODO: test this lmao
	/**
	 * Gets a `num` messages before a given timestamp. Please test this extensively
	 * @param before timestamp to get messages before
	 * @param num number of messages to get
	 * @return a List of messages, or null if any of the following apply: num is less than zero / there are no messages in this chat / some other edge case idk fhade
	 */
	public List<ChatMessage> getMessagesBefore(LocalDateTime before, int num) {
		// if there are no messages or the caller doesnt want messages for some reason
		// or if this chat is deleted
		if (num <= 0 || messages.isEmpty() || this.isDeleted()) {
			// do nothing
			return null;
		}
		// list of matches
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		// cursor as we navigate through the tree
		Position<Entry<TimeButComparable, ChatMessage>> cursor = messageTimes.lookUp(messageTimes.root(), new TimeButComparable(before));
		// if the cursor is NOT a sentinel, AND the message the cursor points to is before the requested timestamp
		if (cursor.getElement() != null && cursor.getElement().getValue().getTimestamp().isBefore(before)) {
			// add the message
			matches.addLast(cursor.getElement().getValue());
		}
		// this loop breaks the second one of two things happens:
		// one, we have enough messages that match the criteria
		// two, there are no more messages before the given timestamp (I THINK lmao)
		while (matches.size() < num) {
			// get the predecessor of the current cursor pos
			Position<Entry<TimeButComparable, ChatMessage>> messageToAdd = messageTimes.inorderPredecessor(cursor);
			// if its null, there are no more messages
			if (messageToAdd == null) {
				// and we can duck out
				return matches;
			}
			// if the position is NOT a sentinel and has NOT been deleted (it shouldn't be here if it is, but sue me)
			if (messageToAdd.getElement() != null && !messageToAdd.getElement().getValue().isDeleted()) {
				// add it to the list of matches
				matches.addLast(messageToAdd.getElement().getValue());
			}
			// update the cursor
			cursor = messageToAdd;
		}
		// return the list of matches
		return matches;
	}
	
	private void checkIndex(int index) {
		if (index < 0 || index >= messages.size()) {
			throw new IndexOutOfBoundsException();
		}
	}
	
	/**
	 * Gets the latest messages in this chat.
	 * Theoretical O(logn + O(num)) runtime unfortunately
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
			return null;
		}
		// make our list of messages
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		// find the latest message in the tree
		Position<Entry<Integer, ChatMessage>> cursor = messages.treeMax(messages.root());
		// this loop breaks when either:
		// we have enough matches, or
		// there are no more messages
		while (matches.size() < num && cursor != null) {
//			System.out.println("checking: " + cursor.getElement());
			// we love debugging
			if (cursor.getElement() != null && cursor.getElement().getValue().isDeleted()) {
				System.out.println("BEEP BEEP DELETED MESSAGE STILL IN MAP!!!");
				System.out.println(cursor.getElement().getValue());
			}
			// if the current element is not a sentinel node and has not been deleted (if its deleted it shouldnt be here, but shhh)
			if (cursor.getElement() != null && !cursor.getElement().getValue().isDeleted()) {
//				System.out.println("adding element: " + cursor.getElement().getValue());
				// add it to the list
				matches.addLast(cursor.getElement().getValue());
			}
			// find the previous message
			cursor = messages.inorderPredecessor(cursor);
		}
		// return the list
		return matches;
	}
//	
//	public List<ChatMessage> getMessages(int low, int high) {
//		checkIndex(low);
//		checkIndex(high);
//		return messages.subList(low, high);
//	}

	// search first 10, or none
	public List<ChatMessage> getMessages(Alter sender) {
		if (messages.isEmpty() || this.isDeleted()) {
			return null;
		}
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.values()) {
			if (message.getSender().equals(sender)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches.reversed();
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
	public List<ChatMessage> search(String content) {
		if (this.isDeleted() || content == null) {
			return null;
		}
		if (messages.isEmpty()) {
			return new ArrayList<ChatMessage>();
		}
		content = content.toLowerCase();
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.values()) {
			if (message.getContent().toLowerCase().contains(content)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches.reversed();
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
	
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Chat)) {
			return false;
		}
		return ((Chat)o).getID() == this.getID();
	}
}
