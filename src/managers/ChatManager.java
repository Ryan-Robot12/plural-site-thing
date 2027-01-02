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
	
	public ChatManager() {
		this(new ArrayList<Chat>());
	}
	
	public ChatManager(List<Chat> initialChats) {
		this.numDeletedChats = 0;
		// scuffed but thisll only run once when the thing starts up so
		// scuffed it will be
		this.chats = new AdjacencyMapGraph<Alter, Chat>();
		this.vertices = new HashMap<Alter, Graph.Vertex<Alter>>();
		// for each chat in the initial list
		for (Chat chat : initialChats) {
//			System.out.println("first: " + chat.getFirstAlter());
//			System.out.println("second: " + chat.getSecondAlter());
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

	public Chat getChat(Alter alter1, Alter alter2) {
		if (alter1 == null || alter2 == null) {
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

	public Iterable<Graph.Edge<Chat>> getAllChats() {
		return chats.edges();
	}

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
	
	public boolean deleteChat(Chat chat) {
		if (chat == null) {
			return false;
		}
		if (chat.isDeleted()) {
			return true;
		}
		return this.deleteChat(chat.getFirstAlter(), chat.getSecondAlter());
	}

	public boolean deleteChat(Alter alter1, Alter alter2) {
		if (alter1 == null || alter2 == null) {
			return false;
		}
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return false;
		}
		Graph.Edge<Chat> toDelete = chats.getEdge(v1, v2);
		if (toDelete == null) {
			return false;
		}
		toDelete.getElement().delete();
		chats.removeEdge(toDelete);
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
