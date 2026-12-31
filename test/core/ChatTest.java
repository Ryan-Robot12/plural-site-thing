package core;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import core.Alter;
import data.ChatMessage;

class ChatTest {
	private void wait(int ms) {
        try {
			Thread.sleep(ms, 0);
		} catch (InterruptedException e) {
			fail();
		}
	}
	
	@Test
	void testGetMessagesBefore() {
		LocalDateTime t0 = LocalDateTime.now();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertTrue(chat.getMessagesBefore(t0, 5).isEmpty());
		assertTrue(chat.getMessagesBefore(t0, 0).isEmpty());
		assertTrue(chat.getMessagesBefore(t0, -5).isEmpty());
		
		wait(50);
		chat.sendMessage(alter1, "first", null);
		wait(100);
		LocalDateTime t1 = LocalDateTime.now();
		wait(100);
		
		chat.sendMessage(alter2, "second", null);
		wait(100);
		LocalDateTime t2 = LocalDateTime.now();
		wait(100);
		
		LocalDateTime t3 = LocalDateTime.now();
		wait(50);
		int id3 = chat.sendMessage(alter1, "third", null);
		wait(100);
		
		LocalDateTime t4 = LocalDateTime.now();
//		System.out.println("1");
		List<ChatMessage> messages = chat.getMessagesBefore(t3, 5);
		assertEquals(2, messages.size());
		assertEquals("first", messages.get(1).getContent());
		assertEquals("second", messages.get(0).getContent());
		
//		System.out.println("2");
		messages = chat.getMessagesBefore(t2, 5);
		assertEquals(2, messages.size());
		assertEquals("first", messages.get(1).getContent());
		assertEquals("second", messages.get(0).getContent());
		
//		System.out.println("3");
		messages = chat.getMessagesBefore(t1, 5);
		assertEquals(1, messages.size());
		assertEquals("first", messages.get(0).getContent());
		
//		System.out.println("4");
		messages = chat.getMessagesBefore(t0, 5);
		assertEquals(0, messages.size());

//		System.out.println("5");
		messages = chat.getMessagesBefore(t4, 5);
		assertEquals(3, messages.size());
		assertEquals("first", messages.get(2).getContent());
		assertEquals("second", messages.get(1).getContent());
		assertEquals("third", messages.get(0).getContent());
		
		assertTrue(chat.deleteMessage(id3));
		messages = chat.getMessagesBefore(t4, 5);
		assertEquals(2, messages.size());
		assertEquals("first", messages.get(1).getContent());
		assertEquals("second", messages.get(0).getContent());

		messages = chat.getMessagesBefore(t4, 1);
		assertEquals(1, messages.size());
		assertEquals("second", messages.get(0).getContent());
	}
	
	@Test
	void testGetMessagesAfter() {
		LocalDateTime t0 = LocalDateTime.now();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertTrue(chat.getMessagesBefore(t0, 5).isEmpty());
		assertTrue(chat.getMessagesBefore(t0, 0).isEmpty());
		assertTrue(chat.getMessagesBefore(t0, -5).isEmpty());
		wait(50);
		
		LocalDateTime t1 = LocalDateTime.now();
		wait(100);
		chat.sendMessage(alter1, "first", null);
		wait(100);
		
		LocalDateTime t2 = LocalDateTime.now();
		wait(100);
		int id2 = chat.sendMessage(alter2, "second", null);
		wait(100);
		
		LocalDateTime t3 = LocalDateTime.now();
		wait(100);
		chat.sendMessage(alter1, "third", null);
		wait(50);
		LocalDateTime t4 = LocalDateTime.now();

		List<ChatMessage> messages = chat.getMessagesAfter(t3, 5);
		assertEquals(1, messages.size());
		assertEquals("third", messages.get(0).getContent());

		messages = chat.getMessagesAfter(t2, 5);
		assertEquals(2, messages.size());
		assertEquals("third", messages.get(0).getContent());
		assertEquals("second", messages.get(1).getContent());

		messages = chat.getMessagesAfter(t1, 5);
		assertEquals(3, messages.size());
		assertEquals("third", messages.get(0).getContent());
		assertEquals("second", messages.get(1).getContent());
		assertEquals("first", messages.get(2).getContent());
		
		assertTrue(chat.deleteMessage(id2));
		assertEquals(2, chat.numMessages());

		messages = chat.getMessagesAfter(t3, 5);
		assertEquals(1, messages.size());
		assertEquals("third", messages.get(0).getContent());

		messages = chat.getMessagesAfter(t2, 5);
		assertEquals(1, messages.size());
		assertEquals("third", messages.get(0).getContent());

		messages = chat.getMessagesAfter(t1, 5);
		assertEquals(2, messages.size());
		assertEquals("third", messages.get(0).getContent());
		assertEquals("first", messages.get(1).getContent());

		messages = chat.getMessagesAfter(t1, 1);
		assertEquals(1, messages.size());
		assertEquals("third", messages.get(0).getContent());
	}

	@Test
	void testRecentMessages() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		assertTrue(chat.getLatestMessages(10).isEmpty());
		
		int id1 = chat.sendMessage(alter1, "first", null);
		int id2 = chat.sendMessage(alter2, "second", null);
		int id3 = chat.sendMessage(alter1, "third", null);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		List<ChatMessage> recents = chat.getLatestMessages(8);
		assertEquals(6, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("third", recents.get(3).getContent());
		assertEquals("second", recents.get(4).getContent());
		assertEquals("first", recents.get(5).getContent());
		
		chat.deleteMessage(id3);
		
		recents = chat.getLatestMessages(8);
		assertEquals(5, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("second", recents.get(3).getContent());
		assertEquals("first", recents.get(4).getContent());
	}
	
	@Test
	void testGetMessages() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		
		int id1 = chat.sendMessage(alter1, "first", null);
		int id2 = chat.sendMessage(alter2, "second", null);
		int id3 = chat.sendMessage(alter1, "third", null);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		Iterator<ChatMessage> recents = chat.iterableMessages().iterator();
		assertTrue(recents.hasNext());
		
		assertEquals("sixth", recents.next().getContent());
		assertTrue(recents.hasNext());
		assertEquals("fifth", recents.next().getContent());
		assertTrue(recents.hasNext());
		assertEquals("fourth", recents.next().getContent());
		assertTrue(recents.hasNext());
		assertEquals("third", recents.next().getContent());
		assertTrue(recents.hasNext());
		assertEquals("second", recents.next().getContent());
		assertTrue(recents.hasNext());
		assertEquals("first", recents.next().getContent());
		assertFalse(recents.hasNext());
	}
	
	@Test
	void testSentBy() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		
		int id1 = chat.sendMessage(alter1, "first", null);
		int id2 = chat.sendMessage(alter2, "second", null);
		int id3 = chat.sendMessage(alter1, "third", null);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		List<ChatMessage> recents = chat.getMessages(alter2, 10);
		assertEquals(3, recents.size());
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fourth", recents.get(1).getContent());
		assertEquals("second", recents.get(2).getContent());
		
		recents = chat.getMessages(alter2, 2);
		assertEquals(2, recents.size());
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fourth", recents.get(1).getContent());

		recents = chat.getMessages(alter1, 10);
		assertEquals(3, recents.size());
		assertEquals("fifth", recents.get(0).getContent());
		assertEquals("third", recents.get(1).getContent());
		assertEquals("first", recents.get(2).getContent());

		chat.deleteMessage(id3);
		recents = chat.getMessages(alter2, 10);
		assertEquals(3, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fourth", recents.get(1).getContent());
		assertEquals("second", recents.get(2).getContent());

		recents = chat.getMessages(alter1, 10);
		assertEquals(2, recents.size());
		
		assertEquals("fifth", recents.get(0).getContent());
		assertEquals("first", recents.get(1).getContent());
	}
	
	@Test
	void testArchive() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		
		int id1 = chat.sendMessage(alter1, "first", null);
		int id2 = chat.sendMessage(alter2, "second", null);
		int id3 = chat.sendMessage(alter1, "third", null);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		chat.archive();
		assertTrue(chat.isArchived());
		assertFalse(chat.isDeleted());
		
		assertEquals(-1, chat.sendMessage(alter1, "seventh", null));
		Alter alter3 = new Alter("ghi", "789");
		assertEquals(-1, chat.sendMessage(alter3, "eighth", null));
		
		assertFalse(chat.deleteMessage(id1));
		assertFalse(chat.deleteMessage(id2));
		assertFalse(chat.deleteMessage(id3));
		assertFalse(chat.deleteMessage(id4));
		assertFalse(chat.deleteMessage(id5));
		assertFalse(chat.deleteMessage(id6));
		
		List<ChatMessage> recents = chat.getLatestMessages(8);
		assertEquals(6, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("third", recents.get(3).getContent());
		assertEquals("second", recents.get(4).getContent());
		assertEquals("first", recents.get(5).getContent());
	}
	
	@Test
	void testDelete() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		assertFalse(chat.deleteMessage(500));
		
		int id1 = chat.sendMessage(alter1, "first", null);
		int id2 = chat.sendMessage(alter2, "second", null);
		int id3 = chat.sendMessage(alter1, "third", null);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		int id6 = chat.sendMessage(alter2, "sixth", null);

		Alter alter3 = new Alter("ghi", "789");
		assertEquals(-2, chat.sendMessage(alter3, "eighth", null));
		ChatMessage toTest = chat.getMessageById(id2);
		assertEquals("second", toTest.getContent());
		toTest.delete();
		assertFalse(chat.deleteMessage(toTest));
		assertFalse(chat.deleteMessage(-5));
		
		chat.delete();
		assertFalse(chat.isArchived());
		assertTrue(chat.isDeleted());
		chat.delete();
		assertFalse(chat.isArchived());
		assertTrue(chat.isDeleted());
		
		assertNull(chat.getLatestMessages(-1));
		assertEquals(-1, chat.sendMessage(alter1, "seventh", null));
		
		assertFalse(chat.deleteMessage(id1));
		assertFalse(chat.deleteMessage(id2));
		assertFalse(chat.deleteMessage(id3));
		assertFalse(chat.deleteMessage(id4));
		assertFalse(chat.deleteMessage(id5));
		assertFalse(chat.deleteMessage(id6));
		assertFalse(chat.deleteMessage(chat.getMessageById(id6)));
		
		List<ChatMessage> recents = chat.getLatestMessages(8);
		assertNull(recents);
		assertNull(chat.iterableMessages());
		assertNull(chat.getMessages(alter1, 10));
		assertTrue(chat.getMessagesBefore(LocalDateTime.now(), 10).isEmpty());
		assertTrue(chat.getMessagesAfter(LocalDateTime.now(), 10).isEmpty());
		assertNull(chat.messageAfter(toTest));
		assertNull(chat.messageBefore(toTest));
		assertNull(chat.search("six", 10));
	}
	
	@Test
	void testDeleteMessage() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		assertFalse(chat.deleteMessage(500));
		LocalDateTime t1 = LocalDateTime.now();
		wait(50);
		
		int id1 = chat.sendMessage(alter1, "first", null);
		LocalDateTime t2 = LocalDateTime.now();
		wait(50);
		int id2 = chat.sendMessage(alter2, "second", null);
		LocalDateTime t3 = LocalDateTime.now();
		wait(50);
		int id3 = chat.sendMessage(alter1, "third", null);
		LocalDateTime t4 = LocalDateTime.now();
		wait(50);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		LocalDateTime t5 = LocalDateTime.now();
		wait(50);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		LocalDateTime t6 = LocalDateTime.now();
		wait(50);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		wait(50);
		LocalDateTime t7 = LocalDateTime.now();
		
		assertTrue(chat.deleteMessage(id2));
		List<ChatMessage> messages = chat.getMessages();
		assertEquals(5, messages.size());
		assertEquals("sixth", messages.get(0).getContent());
		assertEquals("fifth", messages.get(1).getContent());
		assertEquals("fourth", messages.get(2).getContent());
		assertEquals("third", messages.get(3).getContent());
		assertEquals("first", messages.get(4).getContent());
		
		assertFalse(chat.deleteMessage(id2));
		messages = chat.getMessages();
		assertEquals(5, messages.size());
		assertEquals("sixth", messages.get(0).getContent());
		assertEquals("fifth", messages.get(1).getContent());
		assertEquals("fourth", messages.get(2).getContent());
		assertEquals("third", messages.get(3).getContent());
		assertEquals("first", messages.get(4).getContent());
		
		ChatMessage fifth = chat.getMessageById(id5);
		assertNotNull(fifth);
		assertEquals("fifth", fifth.getContent());
		assertEquals(alter1, fifth.getSender());
		assertEquals(3, fifth.index);
		
		messages = chat.getMessages();
		assertEquals(5, messages.size());
		assertEquals(4, messages.get(0).index);
		assertEquals(3, messages.get(1).index);
		assertEquals(2, messages.get(2).index);
		assertEquals(1, messages.get(3).index);
		assertEquals(0, messages.get(4).index);
		
		assertTrue(chat.deleteMessage(id6));
		messages = chat.getMessages();
		assertEquals(4, messages.size());
		assertEquals("fifth", messages.get(0).getContent());
		assertEquals("fourth", messages.get(1).getContent());
		assertEquals("third", messages.get(2).getContent());
		assertEquals("first", messages.get(3).getContent());

		assertEquals(3, messages.get(0).index);
		assertEquals(2, messages.get(1).index);
		assertEquals(1, messages.get(2).index);
		assertEquals(0, messages.get(3).index);
		
		assertTrue(chat.deleteMessage(id1));
		messages = chat.getMessages();
		assertEquals(3, messages.size());
		assertEquals("fifth", messages.get(0).getContent());
		assertEquals("fourth", messages.get(1).getContent());
		assertEquals("third", messages.get(2).getContent());

		assertEquals(2, messages.get(0).index);
		assertEquals(1, messages.get(1).index);
		assertEquals(0, messages.get(2).index);
	}
	
	@SuppressWarnings("unlikely-arg-type")
	@Test
	void testEdgeCase() {
		Alter alter1 = new Alter("abc", "123");
		assertThrows(IllegalArgumentException.class, () -> new Chat(alter1, alter1, 0));
		Alter alter2 = new Alter("def", "456");
		Chat chat1 = new Chat(alter1, alter2, 0);
		Chat chat2 = new Chat(alter2, alter1, 0);
		Chat chat3 = new Chat(alter2, alter1, 2);
		assertTrue(chat1.isEmpty());
		assertTrue(chat1.equals(chat2));
		assertFalse(chat1.equals(chat3));
		assertFalse(chat1.equals("fish"));
		assertNull(chat1.getMessageById(0));
		assertNull(chat1.getMessageById(5));
		assertNull(chat1.getMessageById(-4));
	}
	
	@Test
	void testInitialMessages() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		List<ChatMessage> initials = new ArrayList<ChatMessage>();
		ChatMessage m1 = new ChatMessage(alter1, LocalDateTime.now(), 0, "first", null);
        wait(100);
		ChatMessage m2 = new ChatMessage(alter2, LocalDateTime.now(), 1, "second", null);
        wait(100);
		ChatMessage m3 = new ChatMessage(alter1, LocalDateTime.now(), 2, "third", null);
        wait(100);
		ChatMessage m4 = new ChatMessage(alter2, LocalDateTime.now(), 3, "fourth", null);
        wait(100);
		ChatMessage m5 = new ChatMessage(alter1, LocalDateTime.now(), 4, "fifth", null);
        wait(100);
		ChatMessage m6 = new ChatMessage(alter2, LocalDateTime.now(), 5, "sixth", null);
		Alter alter3 = new Alter("ghi", "789");
		ChatMessage m7 = new ChatMessage(alter3, LocalDateTime.now(), 6, "seventh", null);
		
		initials.addLast(m1);
		initials.addLast(m2);
		initials.addLast(m3);
		initials.addLast(m4);
		initials.addLast(m5);
		initials.addLast(m6);
		initials.addLast(m7);
		Chat chat = new Chat(alter1, alter2, initials, false, 0);
		
		assertFalse(chat.isEmpty());
		List<ChatMessage> recents = chat.getLatestMessages(10);
		assertEquals(6, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("third", recents.get(3).getContent());
		assertEquals("second", recents.get(4).getContent());
		assertEquals("first", recents.get(5).getContent());
		
		recents = chat.getMessages(alter2, 10);
		assertEquals(3, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fourth", recents.get(1).getContent());
		assertEquals("second", recents.get(2).getContent());

		recents = chat.getMessages(alter1, 10);
		assertEquals(3, recents.size());
		
		assertEquals("fifth", recents.get(0).getContent());
		assertEquals("third", recents.get(1).getContent());
		assertEquals("first", recents.get(2).getContent());

		chat.deleteMessage(m3);
		recents = chat.getMessages(alter2, 10);
		assertEquals(3, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fourth", recents.get(1).getContent());
		assertEquals("second", recents.get(2).getContent());

		recents = chat.getMessages(alter1, 10);
		assertEquals(2, recents.size());
		
		assertEquals("fifth", recents.get(0).getContent());
		assertEquals("first", recents.get(1).getContent());

		recents = chat.getLatestMessages(8);
		assertEquals(5, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("second", recents.get(3).getContent());
		assertEquals("first", recents.get(4).getContent());
	}
	
	@Test
	void searchContent() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertNull(chat.search(null, 10));
		assertEquals(0, chat.search("fish", 10).size());
		
		int id1 = chat.sendMessage(alter1, "i am a fish", null);
		int id2 = chat.sendMessage(alter2, "you are a fish", null);
		int id3 = chat.sendMessage(alter1, "nuh uh :3", null);
		int id4 = chat.sendMessage(alter2, "yuh huh", null);
		int id5 = chat.sendMessage(alter1, "fish-face", null);
		int id6 = chat.sendMessage(alter2, "growls or smth", null);
		
		List<ChatMessage> result = chat.search("fish", 10);
		assertEquals(3, result.size());
		assertEquals("fish-face", result.get(0).getContent());
		assertEquals("you are a fish", result.get(1).getContent());
		assertEquals("i am a fish", result.get(2).getContent());
		
		result = chat.search(" ", 10);
		assertEquals(5, result.size());
		assertEquals("growls or smth", result.get(0).getContent());
		assertEquals("yuh huh", result.get(1).getContent());
		assertEquals("nuh uh :3", result.get(2).getContent());
		assertEquals("you are a fish", result.get(3).getContent());
		assertEquals("i am a fish", result.get(4).getContent());
		
		result = chat.search(" ", 2);
		assertEquals(2, result.size());
		assertEquals("growls or smth", result.get(0).getContent());
		assertEquals("yuh huh", result.get(1).getContent());
	}

	@Test
	void testMessageBefore() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		assertNull(chat.messageAfter(null));
		ChatMessage m = new ChatMessage(alter1, LocalDateTime.now(), 10, "", null);
		assertNull(chat.messageBefore(m));
		
		int id1 = chat.sendMessage(alter1, "first", null);
		wait(50);
		int id2 = chat.sendMessage(alter2, "second", null);
		wait(50);
		int id3 = chat.sendMessage(alter1, "third", null);
		wait(50);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		wait(50);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		wait(50);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		ChatMessage m1 = chat.getMessageById(id1);
		ChatMessage m2 = chat.getMessageById(id2);
		ChatMessage m3 = chat.getMessageById(id3);
		ChatMessage m4 = chat.getMessageById(id4);
		ChatMessage m5 = chat.getMessageById(id5);
		ChatMessage m6 = chat.getMessageById(id6);
		
		assertNull(chat.messageBefore(m1));
		assertEquals(m1, chat.messageBefore(m2));
		assertEquals(m2, chat.messageBefore(m3));
		assertEquals(m3, chat.messageBefore(m4));
		assertEquals(m4, chat.messageBefore(m5));
		assertEquals(m5, chat.messageBefore(m6));
	}
	
	@Test
	void testMessageAfter() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		assertEquals(0, chat.getID());
		assertEquals(alter1, chat.getFirstAlter());
		assertEquals(alter2, chat.getSecondAlter());
		assertFalse(chat.isArchived());
		assertFalse(chat.isDeleted());
		assertNull(chat.messageAfter(null));
		ChatMessage m = new ChatMessage(alter1, LocalDateTime.now(), 10, "", null);
		assertNull(chat.messageAfter(m));
		
		int id1 = chat.sendMessage(alter1, "first", null);
		wait(50);
		int id2 = chat.sendMessage(alter2, "second", null);
		wait(50);
		int id3 = chat.sendMessage(alter1, "third", null);
		wait(50);
		int id4 = chat.sendMessage(alter2, "fourth", null);
		wait(50);
		int id5 = chat.sendMessage(alter1, "fifth", null);
		wait(50);
		int id6 = chat.sendMessage(alter2, "sixth", null);
		
		ChatMessage m1 = chat.getMessageById(id1);
		ChatMessage m2 = chat.getMessageById(id2);
		ChatMessage m3 = chat.getMessageById(id3);
		ChatMessage m4 = chat.getMessageById(id4);
		ChatMessage m5 = chat.getMessageById(id5);
		ChatMessage m6 = chat.getMessageById(id6);
		
		assertEquals(m2, chat.messageAfter(m1));
		assertEquals(m3, chat.messageAfter(m2));
		assertEquals(m4, chat.messageAfter(m3));
		assertEquals(m5, chat.messageAfter(m4));
		assertEquals(m6, chat.messageAfter(m5));
		assertNull(chat.messageAfter(m6));
	}
}
