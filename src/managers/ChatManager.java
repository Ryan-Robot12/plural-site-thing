package managers;

import java.util.*;

import core.Alter;
import core.Chat;
import edu.ncsu.csc316.dsa.graph.AdjacencyMapGraph;
import edu.ncsu.csc316.dsa.graph.Graph;

/**
 * Class for managing the chats between alters
 */
public class ChatManager {
	/**
	 * Graph of chats between different alters
	 */
	private Graph<Alter, Chat> chats;
	/**
	 * Map of alter : graph vertex of that alter
	 */
	private Map<Alter, Graph.Vertex<Alter>> vertices;
	/**
	 * number of deleted chats
	 */
	private int numDeletedChats;
	
	/**
	 * Creates a new blank chat manager with no initial chats
	 */
	public ChatManager() {
		this(new ArrayList<Chat>());
	}
	
	/**
	 * Creates a new ChatManager with the given initial chats
	 * @param initialChats List of initial chats in the graph
	 */
	public ChatManager(List<Chat> initialChats) {
		this.numDeletedChats = 0;
		// setup variables
		this.chats = new AdjacencyMapGraph<Alter, Chat>();
		this.vertices = new HashMap<Alter, Graph.Vertex<Alter>>();
		// for each chat in the initial list
		for (Chat chat : initialChats) {
			Graph.Vertex<Alter> firstVertex = vertices.get(chat.getFirstAlter());
			Graph.Vertex<Alter> secondVertex = vertices.get(chat.getSecondAlter());
			// if the alter hasn't been added to the graph
			if (firstVertex == null) {
				// insert the alter into the graph
				firstVertex = chats.insertVertex(chat.getFirstAlter());
				// insert it into the map
				vertices.put(chat.getFirstAlter(), firstVertex);
//				System.out.println("added first alter: " + chat.getFirstAlter());
			}
			if (secondVertex == null) {
				// insert the alter into the graph
				secondVertex = chats.insertVertex(chat.getSecondAlter());
				// i be stupid as hell sometimes \_(._.)_/
				// insert it into the map
				vertices.put(chat.getSecondAlter(), secondVertex);
//				System.out.println("added second alter: " + chat.getSecondAlter());
			}
			// add the chat to the graph
			// since this graph is undirected, it will show up when you do .outgoingEdges() for both vertices (alters)
			chats.insertEdge(firstVertex, secondVertex, chat);
		}
	}

	/**
	 * Gets a chat between two alters, or null if the chat does not exist
	 * @param alter1 one of the alters in the chat
	 * @param alter2 the other alter in the chat
	 * @return Chat object between the two alters, or null if there is no chat between the two given alters
	 */
	public Chat getChat(Alter alter1, Alter alter2) {
		if (alter1 == null || alter2 == null || alter1.equals(alter2)) {
			return null;
		}
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return null;
		}
		Graph.Edge<Chat> chat = chats.getEdge(v1, v2);
		return chat == null ? null : chat.getElement();
	}

	/**
	 * Gets all chats that an alter has
	 * @param alter1 alter to get the chats for
	 * @return Iterable[Graph.Edge[Chat]], or null if the alter is null or is not in the graph
	 */
	public Iterable<Graph.Edge<Chat>> getChats(Alter alter1) {
		if (alter1 == null) {
			return new ArrayList<Graph.Edge<Chat>>();
		}
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		if (v1 == null) {
			return new ArrayList<Graph.Edge<Chat>>();
		}
		return chats.outgoingEdges(v1);
	}

	/**
	 * Gets all chats in the graph
	 * @return Iterable[Graph.Edge[Chat]] of all chats known to this ChatManager
	 */
	public Iterable<Graph.Edge<Chat>> getAllChats() {
		return chats.edges();
	}

	/**
	 * Creates a new chat between the two given alters
	 * @param alter1 first alter in the chat
	 * @param alter2 the other alter in the chat
	 * @return a reference to the new chat, or null if either alter is null, or alter1.equals(alter2)
	 */
	public Chat newChat(Alter alter1, Alter alter2) {
		if (alter1 == null || alter2 == null || alter1.equals(alter2)) {
			return null;
		}
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null) {
			vertices.put(alter1, chats.insertVertex(alter1));
			v1 = vertices.get(alter1);
		}
		if (v2 == null) {
			vertices.put(alter2, chats.insertVertex(alter2));
			v2 = vertices.get(alter2);
		}
		Chat existingChat = getChat(alter1, alter2);
		if (existingChat != null && !existingChat.isDeleted()) {
			return existingChat;
		}
		Chat newChat = new Chat(alter1, alter2, chats.numEdges() + this.numDeletedChats);
		chats.insertEdge(v1, v2, newChat);
		return newChat;
	}
	
	/**
	 * Deletes the given chat from the graph
	 * @param chat Chat object to delete
	 * @return false if unsuccessful, true if the chat was successfully deleted
	 */
	public boolean deleteChat(Chat chat) {
		// if the chat is null, do nothing
		if (chat == null) {
			return false;
		}
		// if the chat is already deleted, do nothing
		if (chat.isDeleted()) {
			return true;
		}
		// delegate to other deleteChat() method
		return this.deleteChat(chat.getFirstAlter(), chat.getSecondAlter());
	}

	/**
	 * Deletes the given chat from the graph
	 * @param alter1 first alter in the chat
	 * @param alter2 second alter in the chat
	 * @return true if the chat was successfully deleted, false if not
	 */
	public boolean deleteChat(Alter alter1, Alter alter2) {
		// if either alter is null, or theyre the same, do nothing
		if (alter1 == null || alter2 == null || alter1.equals(alter2)) {
			return false;
		}
		// get the vertices of the alters
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		// if either doesnt exist, the chat won't either
		if (v1 == null || v2 == null) {
			return false;
		}
		// get the edge to delete
		Graph.Edge<Chat> toDelete = chats.getEdge(v1, v2);
		// if there is no chat, do nothing
		if (toDelete == null) {
			return false;
		}
		// delete the chat
		toDelete.getElement().delete();
		// remove the edge from the graph
		chats.removeEdge(toDelete);
		// let the user know we're chill
		return true;
	}
	
	public boolean archiveChat(Chat chat) {
		if (chat == null) {
			return false;
		}
		if (chat.isArchived()) {
			return true;
		}
		return this.archiveChat(chat.getFirstAlter(), chat.getSecondAlter());
	}

	public boolean archiveChat(Alter alter1, Alter alter2) {
		if (alter1 == null || alter2 == null) {
			return false;
		}
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return false;
		}
		Graph.Edge<Chat> toArchive = chats.getEdge(v1, v2);
		if (toArchive == null) {
			return false;
		}
		if (toArchive.getElement().isArchived()) {
			return true;
		}
		toArchive.getElement().archive();
		chats.removeEdge(toArchive);
		return true;
	}
}
