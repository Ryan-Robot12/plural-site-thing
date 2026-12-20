package pluralsite.managers;

import java.io.*;
import java.util.*;

/**
  * The Graph interface is based on the implementation developed for use with the
 * textbook:
 *
 * Data Structures and Algorithms in Java, Sixth Edition Michael T. Goodrich,
 * Roberto Tamassia, and Michael H. Goldwasser John Wiley and Sons, 2014
 *
 * @author Dr. King
 * @author Ryan Atack
 *
 * @param <V> the type of vertices in the graph
 * @param <E> the type of edges in the graph
 */
import edu.ncsu.csc316.dsa.graph.Graph;
import pluralsite.data.Alter;
import pluralsite.data.Chat;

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
