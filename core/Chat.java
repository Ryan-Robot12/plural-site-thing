package core;

import java.time.LocalDateTime;
import java.util.*;

import data.ChatMessage;

public class Chat {
	private Alter alter1;
	private Alter alter2;
	private List<ChatMessage> messages;
	private boolean archived;
	private boolean deleted;
	private int id;
	private int currentSearchIndex = -1;
	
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
			this.messages.addLast(message);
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
	
	public void markDeleted() {
		this.deleted = true;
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
	 * @throws IllegalArgumentException if the alter is not one of the two in this chat
	 */
	public void sendMessage(Alter from, String message, List<String> attachmentPaths) {
		if (!(from.equals(alter2)) && !(from.equals(alter1))) {
			throw new IllegalArgumentException("Alter must be one of the two alters in this chat!");
		}
		ChatMessage newMessage = new ChatMessage(from, LocalDateTime.now(), messages.size(), message, attachmentPaths);
		messages.addLast(newMessage);
	}

	public boolean deleteMessage(ChatMessage message) {
		if (message == null) {
			return false;
		}
		message.delete();
		return true;
	}

	public ChatMessage deleteMessage(int messageID) {
		return messages.remove(messageID);
	}

	public List<ChatMessage> getMessages() {
		return messages;
	}

	public List<ChatMessage> getMessagesAfter(LocalDateTime after) {
		int id = messageAfterSearchHelper(after);
		if (id < 0 || id >= messages.size()) {
			return null;
		}
		return messages.subList(id, messages.size());
	}

	public List<ChatMessage> getMessagesBefore(LocalDateTime before) {
		int id = messageBeforeSearchHelper(before);
		if (id < 0 || id >= messages.size()) {
			return null;
		}
		return messages.subList(0, id);
	}
	
	// TODO: potential issue with timestamps
	// make sure to use server time for everything lol
	private int messageBeforeSearchHelper(LocalDateTime before) {
		if (messages == null || before == null || messages.isEmpty()) {
			return -1;
		}

		int low = 0;
		int high = messages.size() - 1;
		int result = -1;

		while (low <= high) {
			int mid = low + (high - low) / 2;
			LocalDateTime timestamp = messages.get(mid).getTimestamp();

			if (timestamp.isEqual(before)) {
				return mid;
			}
			if (timestamp.isBefore(before)) {
				result = mid;
				low = mid + 1;
			} else {
				high = mid - 1;
			}
		}

		return result;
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
	
	public List<ChatMessage> getLatestMessages(int num) {
		checkIndex(num);
		return messages.subList(num - 1, messages.size() - 1);
	}
	
	public List<ChatMessage> getMessages(int low, int high) {
		checkIndex(low);
		checkIndex(high);
		return messages.subList(low, high);
	}

	// search first 10, or none
	public List<ChatMessage> getMessages(Alter sender) {
		if (messages.isEmpty()) {
			return null;
		}
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages) {
			if (message.getSender().equals(sender)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}

	// search first 10, or none
	public List<ChatMessage> getMessages(Alter sender, boolean hasSeenFirstPage) {
		if (messages.isEmpty()) {
			return null;
		}
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.subList(this.currentSearchIndex, messages.size())) {
			if (message.getSender().equals(sender)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}

	public List<ChatMessage> search(String content) {
		if (messages.isEmpty()) {
			return null;
		}
		this.currentSearchIndex = 0;
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages) {
			if (message.getContent().contains(content)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}

	public List<ChatMessage> search(String content, boolean hasSeenFirstPage) {
		if (messages.isEmpty()) {
			return null;
		}
		List<ChatMessage> matches = new ArrayList<ChatMessage>();
		for (ChatMessage message : messages.subList(currentSearchIndex, messages.size())) {
			if (message.getContent().contains(content)) {
				matches.addLast(message);
				if (matches.size() >= 10) {
					return matches;
				}
			}
			this.currentSearchIndex++;
		}
		return matches;
	}
	
	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Chat)) {
			return false;
		}
		return ((Chat)o).getID() == this.getID();
	}
}
