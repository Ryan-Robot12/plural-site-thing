package test.core;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import core.Alter;
import core.Chat;
import data.ChatMessage;

class ChatTest {

	@Test
	void testSearching() {
		LocalDateTime t0 = LocalDateTime.now();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Chat chat = new Chat(alter1, alter2, 0);
		
		chat.sendMessage(alter1, "first", null);
		LocalDateTime t1 = LocalDateTime.now();
		try {
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {}
		
		chat.sendMessage(alter2, "second", null);
		try {
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {}
		LocalDateTime t2 = LocalDateTime.now();
		try {
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {}
		
		LocalDateTime t3 = LocalDateTime.now();
		chat.sendMessage(alter1, "third", null);
		try {
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {}
		
		LocalDateTime t4 = LocalDateTime.now();
		System.out.println("1");
		List<ChatMessage> messages = chat.getMessagesBefore(t3, 5);
		assertEquals(2, messages.size());
		assertEquals("first", messages.get(1).getContent());
		assertEquals("second", messages.get(0).getContent());
		
		System.out.println("2");
		messages = chat.getMessagesBefore(t2, 5);
		assertEquals(2, messages.size());
		assertEquals("first", messages.get(1).getContent());
		assertEquals("second", messages.get(0).getContent());
		
		System.out.println("3");
		messages = chat.getMessagesBefore(t1, 5);
		assertEquals(1, messages.size());
		assertEquals("first", messages.get(0).getContent());
		
		System.out.println("4");
		messages = chat.getMessagesBefore(t0, 5);
		assertEquals(0, messages.size());

		System.out.println("5");
		messages = chat.getMessagesBefore(t4, 5);
		assertEquals(3, messages.size());
		assertEquals("first", messages.get(2).getContent());
		assertEquals("second", messages.get(1).getContent());
		assertEquals("third", messages.get(0).getContent());
		
	}

}
