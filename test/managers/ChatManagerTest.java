package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import core.Alter;
import core.Chat;
import data.ChatMessage;
import edu.ncsu.csc316.dsa.graph.Graph;
import edu.ncsu.csc316.dsa.graph.Graph.Edge;

class ChatManagerTest {
	private void wait(int ms) {
        try {
			Thread.sleep(ms, 0);
		} catch (InterruptedException e) {
			fail();
		}
	}

	@Test
	void testEmpty() {
		ChatManager manager = new ChatManager();
		Alter alter1 = new Alter("abc", "123");
		
		assertFalse(manager.getAllChats().iterator().hasNext());
		
		assertFalse(manager.archiveChat(alter1, null));
		assertFalse(manager.archiveChat(null, alter1));

		assertFalse(manager.deleteChat(alter1, null));
		assertFalse(manager.deleteChat(null, alter1));
		
		assertNull(manager.newChat(alter1, null));
		assertNull(manager.newChat(null, alter1));
		
		assertNull(manager.getChat(null, alter1));
		assertNull(manager.getChat(alter1, null));
		
		assertNull(manager.newChat(alter1, alter1));
		
		assertFalse(manager.deleteChat(null));
		
		assertFalse(manager.getChats(null).iterator().hasNext());
		assertFalse(manager.getChats(alter1).iterator().hasNext());
		
		assertFalse(manager.archiveChat(null));
	}
	
	@Test
	void testSimpleChatting() {
		ChatManager manager = new ChatManager();

		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		
		Chat newChat = manager.newChat(alter1, alter2);
		assertTrue(newChat.isEmpty());
		
		newChat.sendMessage(alter1, "first", null);
		wait(50);
		newChat.sendMessage(alter2, "second", null);
		wait(50);
		newChat.sendMessage(alter1, "third", null);
		
		// ouuu tricky
		Chat toCheck = manager.getChat(alter2, alter1);
		assertEquals(3, toCheck.numMessages());
		List<ChatMessage> messages = toCheck.getLatestMessages(5);
		assertEquals(3, messages.size());
		assertEquals("third", messages.get(0).getContent());
		assertEquals("second", messages.get(1).getContent());
		assertEquals("first", messages.get(2).getContent());
		
		assertEquals(newChat, manager.getChat(alter1, alter2));
		
		assertTrue(manager.deleteChat(alter1, alter2));
		assertTrue(manager.deleteChat(toCheck));
		
		newChat = manager.newChat(alter1, alter2);
		assertTrue(newChat.isEmpty());
		assertTrue(manager.deleteChat(newChat));
	}
	
	@Test
	void testDeleteLogics() {
		ChatManager manager = new ChatManager();

		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		Chat newChat = manager.newChat(alter1, alter2);
		assertTrue(newChat.isEmpty());
		assertTrue(manager.deleteChat(newChat));
		
		newChat = manager.newChat(alter1, alter2);
		assertEquals(newChat, manager.newChat(alter1, alter2));
		
		assertFalse(manager.deleteChat(alter1, alter3));
		assertFalse(manager.deleteChat(alter3, alter2));
		
		newChat.delete();
		assertTrue(manager.deleteChat(newChat));
		
		assertTrue(manager.deleteChat(alter1, alter2));
		Chat secondChat = manager.newChat(alter1, alter3);
		assertFalse(manager.deleteChat(alter2, alter3));
		
		Iterator<Edge<Chat>> chats = manager.getChats(alter1).iterator();
		assertTrue(chats.hasNext());
		
		assertEquals(secondChat, chats.next().getElement());
		assertFalse(chats.hasNext());
	}
	
	@Test
	void testArchive() {
		ChatManager manager = new ChatManager();

		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		Chat newChat = manager.newChat(alter1, alter2);
		assertTrue(newChat.isEmpty());
		assertTrue(manager.archiveChat(newChat));
		
		newChat = manager.newChat(alter1, alter2);
		assertEquals(newChat, manager.newChat(alter1, alter2));
		
		assertFalse(manager.archiveChat(alter1, alter3));
		assertFalse(manager.archiveChat(alter3, alter2));
		
		newChat.archive();
		assertTrue(manager.archiveChat(newChat));
		
		assertTrue(manager.archiveChat(alter1, alter2));
		Chat secondChat = manager.newChat(alter1, alter3);
		assertFalse(manager.archiveChat(alter2, alter3));
		
		Iterator<Edge<Chat>> chats = manager.getChats(alter1).iterator();
		assertTrue(chats.hasNext());
		
		assertEquals(newChat, chats.next().getElement());
		assertTrue(chats.hasNext());
		
		assertEquals(secondChat, chats.next().getElement());
		assertFalse(chats.hasNext());
	}
	
	@Test
	void testInitialChats() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		List<ChatMessage> c12Messages = new LinkedList<ChatMessage>();
		c12Messages.addLast(new ChatMessage(alter1, LocalDateTime.now(), 0, "first in 12", null));
		wait(50);
		c12Messages.addLast(new ChatMessage(alter2, LocalDateTime.now(), 1, "second in 12", null));
		wait(50);
		c12Messages.addLast(new ChatMessage(alter1, LocalDateTime.now(), 2, "third in 12", null));
		wait(50);
		
		List<ChatMessage> c13Messages = new LinkedList<ChatMessage>();
		c13Messages.addLast(new ChatMessage(alter3, LocalDateTime.now(), 0, "first in 13", null));
		wait(50);
		c13Messages.addLast(new ChatMessage(alter1, LocalDateTime.now(), 1, "second in 13", null));
		wait(50);
		c13Messages.addLast(new ChatMessage(alter3, LocalDateTime.now(), 2, "third in 13", null));
		wait(50);
		
		List<ChatMessage> c23Messages = new LinkedList<ChatMessage>();
		c23Messages.addLast(new ChatMessage(alter2, LocalDateTime.now(), 0, "first in 23", null));
		wait(50);
		c23Messages.addLast(new ChatMessage(alter3, LocalDateTime.now(), 1, "second in 23", null));
		wait(50);
		c23Messages.addLast(new ChatMessage(alter2, LocalDateTime.now(), 2, "third in 23", null));
		wait(50);
		
		Chat c12 = new Chat(alter1, alter2, c12Messages, false, 0);
		Chat c13 = new Chat(alter1, alter3, c13Messages, false, 1);
		Chat c23 = new Chat(alter2, alter3, c23Messages, false, 2);
		
		List<Chat> initialChats = new LinkedList<Chat>();
		initialChats.addLast(c12);
		initialChats.addLast(c13);
		initialChats.addLast(c23);
		ChatManager manager = new ChatManager(initialChats);
		
		Iterator<Graph.Edge<Chat>> chats = manager.getAllChats().iterator();
		assertTrue(chats.hasNext());
		
		assertEquals(c12, chats.next().getElement());
		assertTrue(chats.hasNext());
		
		assertEquals(c13, chats.next().getElement());
		assertTrue(chats.hasNext());
		
		assertEquals(c23, chats.next().getElement());
		assertFalse(chats.hasNext());
		
		Chat checkC12 = manager.getChat(alter1, alter2);
		List<ChatMessage> c12MessagesCheck = checkC12.getLatestMessages(5);
		assertEquals(3, c12MessagesCheck.size());
		
		assertEquals("third in 12", c12MessagesCheck.get(0).getContent());
		assertEquals("second in 12", c12MessagesCheck.get(1).getContent());
		assertEquals("first in 12", c12MessagesCheck.get(2).getContent());
		
		Chat checkC13 = manager.getChat(alter1, alter3);
		List<ChatMessage> c13MessagesCheck = checkC13.getLatestMessages(5);
		assertEquals(3, c13MessagesCheck.size());
		
		assertEquals("third in 13", c13MessagesCheck.get(0).getContent());
		assertEquals("second in 13", c13MessagesCheck.get(1).getContent());
		assertEquals("first in 13", c13MessagesCheck.get(2).getContent());
		
		Chat checkC23 = manager.getChat(alter2, alter3);
		List<ChatMessage> c23MessagesCheck = checkC23.getLatestMessages(5);
		assertEquals(3, c23MessagesCheck.size());
		
		assertEquals("third in 23", c23MessagesCheck.get(0).getContent());
		assertEquals("second in 23", c23MessagesCheck.get(1).getContent());
		assertEquals("first in 23", c23MessagesCheck.get(2).getContent());
	}
	
	// i didnt forget to implement hashCode() for hash maps
	// you did
	// lmao
//	@Test
//	void testHashMapAlterHashing() {
//		Alter alter1 = new Alter("abc", "123");
//		Alter alter1Dup = new Alter("abc", "123");
//		Alter alter2 = new Alter("def", "456");
//		Alter alter3 = new Alter("ghi", "789");
//		
//		assertTrue(alter1.equals(alter1Dup));
//		assertFalse(alter1.equals(alter2));
//		assertFalse(alter1.equals(alter3));
//		assertFalse(alter2.equals(alter3));
//		
//		Map<Alter, Integer> map = new HashMap<Alter, Integer>();
//		map.put(alter1, 1);
//		map.put(alter2, 2);
//		map.put(alter3, 3);
//		map.put(alter1Dup, 12);
//		
//		assertEquals(12, map.get(alter1Dup));
//		assertEquals(12, map.get(alter1));
//		assertEquals(2, map.get(alter2));
//		assertEquals(3, map.get(alter3));
//	}
}
