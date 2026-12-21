package managers;

import java.io.*;
import java.util.*;

import core.Alter;
import core.Chat;
import edu.ncsu.csc316.dsa.graph.Graph;

public class ChatManager {

	private Graph<Alter, Chat> alterChats;
	
	public ChatManager(Graph<Alter, Chat> initialChats) {
		
	}

	public Chat getChat(Alter alter1, Alter alter2) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<Chat> getChats(Alter alter1) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public List<Chat> getAllChats() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public boolean newChat(Alter alter1, Alter alter2) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

}
