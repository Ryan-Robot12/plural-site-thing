package data;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

import core.Alter;
import edu.ncsu.csc316.dsa.Position;

/**
 * Helper class for representing messages in chats between alters
 */
public class ChatMessage implements Comparable<ChatMessage> {
	/**
	 * Alter that sent the message
	 */
	private Alter sender;
	/**
	 * Server timestamp of when the message was sent
	 */
	private LocalDateTime timestamp;
	/**
	 * ID of this message
	 */
	private int id;
	/**
	 * Content of this message
	 */
	private String content;
	/**
	 * Map of attachment IDs : the attachment object
	 */
	private Map<Integer, Attachment> attachments;
	/**
	 * If this attachment has been marked as deleted.
	 * If true, will not be saved to the disk
	 */
	private boolean deleted;
	public int index;

	/**
	 * Creates a new ChatMessage
	 * @param sender alter that sent this message
	 * @param timestamp server timestamp of this message
	 * @param id ID of this message
	 * @param content content of this message
	 * @param attachmentPaths any attachment paths, if necessary
	 */
	public ChatMessage(Alter sender, LocalDateTime timestamp, int id, String content, List<String> attachmentPaths) {
		this.sender = sender;
		this.timestamp = timestamp;
		this.id = id;
		this.content = content;
		this.attachments = new HashMap<Integer, Attachment>();
		if (attachmentPaths != null) {
			for (String path : attachmentPaths) {
				File tmp = new File(path);
				if (!tmp.exists() || tmp.isDirectory()) {
					continue;
				}
				Attachment newAttachment = new Attachment(path, Attachment.attachmentNum);
				attachments.put(newAttachment.getId(), newAttachment);
			}
		}
		this.deleted = false;
	}
	
	/**
	 * Deletes this message, and any attachments
	 */
	public void delete() {
		this.removeAllAttachments();
		this.deleted = true;
	}

	/**
	 * Returns true if this message has been marked as deleted
	 * @return True if deleted
	 */
	public boolean isDeleted() {
		return deleted;
	}
	
	/**
	 * Returns the alter that sent this message
	 * @return the alter
	 */
	public Alter getSender() {
		return sender;
	}

	/**
	 * Gets the server timestamp of this message
	 * @return LocalDateTime of the timestamp
	 */
	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	/**
	 * Gets the ID of this message
	 * @return the ID of this message
	 */
	public int getId() {
		return id;
	}

	/**
	 * Sets the ID of this message
	 * @return the ID of this message
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * Gets the content of this message
	 * @return the content of this message
	 */
	public String getContent() {
		return content;
	}

	/**
	 * Edits the contents of this message
	 * @param content the new content of this message
	 */
	public void editMessage(String content) {
		this.content = content;
	}
	
	/**
	 * Note: This method is why the attachments are a Map instead of a List.
	 * If list, O(n^2) runtime, if map O(n) expected runtime.
	 * 
	 * Removes a given number of attachments from this message
	 * @param ids list of attachment IDs to delete
	 * @return the number of attachments that were removed (e.g. matched IDs given)
	 */
	public int removeAttachments(List<Integer> ids) {
		int numRemoved = 0;
		for (Integer id : ids) {
			Attachment tmp = attachments.remove(id);
			tmp.delete();
			if (tmp != null) {
				numRemoved++;
			}
		}
		return numRemoved;
	}
	
	/**
	 * Marks all attachments as deleted and remove them from the map
	 * @return the number of removed attachments
	 */
	public int removeAllAttachments() {
		int numRemoved = 0;
		for (Attachment a : this.getAttachments()) {
			a.delete();
			numRemoved++;
		}
		this.attachments = new HashMap<Integer, Attachment>();
		return numRemoved;
	}
	
	/**
	 * Gets the number of attachments in this message
	 * @return the number of attachments
	 */
	public int numAttachments() {
		return attachments.size();
	}

	/**
	 * Returns an Iterable of attachments in this message
	 * @return Iterable<Attachment> of this message
	 */
	public Iterable<Attachment> getAttachments() {
		return attachments.values();
	}

	@Override
	public int compareTo(ChatMessage o) {
		return this.getTimestamp().compareTo(o.getTimestamp());
	}
	
	@Override
	public String toString() {
		return "alter with id " + this.getSender().getAlterID() + " sent '" + this.getContent() + "' at " + this.getTimestamp().toString();
	}
}
