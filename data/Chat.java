package pluralsite.data;

import java.io.*;
import java.util.*;

public class Chat {

	private Alter alter1;
	private Alter alter2;
	private List<ChatMessage> messages;
	private boolean archived;
	private boolean deleted;

	public Chat(Alter alter1, Alter alter2) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public Chat(Alter alter1, Alter alter2, List<ChatMessage> initialMessages) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public boolean sendMessage(Alter from, String message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public ChatMessage deleteMessage(ChatMessage message) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<String> getMessages() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<String> getMessages(Date latest) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<String> getMessages(int num) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<String> getMessages(Alter sender) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<String> search(Alter from, String content, Date before, Date after) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

}
