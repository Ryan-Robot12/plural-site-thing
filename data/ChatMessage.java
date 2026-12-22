package data;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

import core.Alter;

public class ChatMessage implements Comparable<ChatMessage> {
	private Alter sender;
	private LocalDateTime timestamp;
	private int id;
	private String content;
	private Map<Integer, Attachment> attachments;
	private boolean deleted;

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
	
	public void delete() {
		this.deleted = true;
	}
	
	public boolean isDeleted() {
		return deleted;
	}
	
	public Alter getSender() {
		return sender;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public int getId() {
		return id;
	}

	public String getContent() {
		return content;
	}

	public void editMessage(String content) {
		this.content = content;
	}
	
	public int removeAttachments(List<Integer> ids) {
		int numRemoved = 0;
		for (Integer id : ids) {
			Attachment tmp = attachments.remove(id);
			if (tmp != null) {
				numRemoved++;
			}
		}
		return numRemoved;
	}

	public Iterable<Attachment> getAttachments() {
		return attachments.values();
	}

	@Override
	public int compareTo(ChatMessage o) {
		return this.getId() > o.getId() ? 1 : this.getId() < o.getId() ? -1 : 0;
	}
}
