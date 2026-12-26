package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.Test;

import core.Alter;
import core.Chat;
import data.ChatMessage;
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
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		Alter alter6 = new Alter("pqr", "678");
		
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
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		Alter alter6 = new Alter("pqr", "678");
		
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
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		Alter alter6 = new Alter("pqr", "678");
		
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
}
