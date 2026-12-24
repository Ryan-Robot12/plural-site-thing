package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;

import org.junit.jupiter.api.Test;

import core.Alter;
import data.Relationship;
import edu.ncsu.csc316.dsa.graph.Graph;

class RelationshipManagerTest {

	@Test
	void testGetRelationships() {
		RelationshipManager manager = new RelationshipManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		// these two are for an edge case in addRelationship where neither alter is in the graph
		Alter alter5 = new Alter("mno", "345");
		Alter alter6 = new Alter("pqr", "678");

		assertNull(manager.getRelationship(alter1, alter2));
		assertFalse(manager.getRelationships(alter3).iterator().hasNext());
		manager.addAlter(alter4);
		// this should do nothing:
		manager.addAlter(alter4);
		
		Iterator<Graph.Edge<Relationship>> iter = manager.getRelationships(alter1).iterator();
		assertFalse(iter.hasNext());

		iter = manager.getRelationships(alter2).iterator();
		assertFalse(iter.hasNext());
		
		iter = manager.getRelationships(alter3).iterator();
		assertFalse(iter.hasNext());
		
		iter = manager.getRelationships(alter4).iterator();
		assertFalse(iter.hasNext());
		
		/**
		 * alter1 -> protector/partner/cg -> alter2
		 * alter1 -> partner -> alter3
		 * alter1 -> caregiver -> alter4
		 * alter2 -> sibling -> alter4
		 */
		manager.addRelationship(alter1, alter2, "protector/partner/caregiver");
		manager.addRelationship(alter1, alter3, "partner");
		manager.addRelationship(alter1, alter4, "caregiver");
		manager.addRelationship(alter2, alter4, "sibling");
		manager.addRelationship(alter5, alter6, "cousin");
		manager.addRelationship(alter6, alter5, "tormentor /silly");
		
		assertNull(manager.getRelationship(alter3, alter4));

		assertEquals("protector/partner/caregiver", manager.getRelationship(alter1, alter2));
		assertNull(manager.getRelationship(alter2, alter1));
		
		assertEquals("partner", manager.getRelationship(alter1, alter3));
		assertNull(manager.getRelationship(alter3, alter1));

		assertEquals("caregiver", manager.getRelationship(alter1, alter4));
		assertNull(manager.getRelationship(alter4, alter1));

		assertEquals("sibling", manager.getRelationship(alter2, alter4));
		assertNull(manager.getRelationship(alter4, alter2));

		assertEquals("cousin", manager.getRelationship(alter5, alter6));
		assertEquals("tormentor /silly", manager.getRelationship(alter6, alter5));
	}
	
	@Test
	void testRemoveRelationship() {
		RelationshipManager manager = new RelationshipManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");

		assertFalse(manager.removeRelationship(alter1, alter2));
		manager.addAlter(alter3);
		manager.addAlter(alter4);
		
		/**
		 * alter1 -> protector/partner/cg -> alter2
		 * alter1 -> partner -> alter3
		 * alter1 -> caregiver -> alter4
		 * alter2 -> sibling -> alter4
		 */
		manager.addRelationship(alter1, alter2, "protector/partner/caregiver");
		manager.addRelationship(alter1, alter3, "partner");
		manager.addRelationship(alter1, alter4, "caregiver");
		manager.addRelationship(alter2, alter4, "sibling");
		
		// check our work
		assertEquals("protector/partner/caregiver", manager.getRelationship(alter1, alter2));
		assertNull(manager.getRelationship(alter2, alter1));
		
		assertEquals("partner", manager.getRelationship(alter1, alter3));
		assertNull(manager.getRelationship(alter3, alter1));

		assertEquals("caregiver", manager.getRelationship(alter1, alter4));
		assertNull(manager.getRelationship(alter4, alter1));

		assertEquals("sibling", manager.getRelationship(alter2, alter4));
		assertNull(manager.getRelationship(alter4, alter2));
		
		assertFalse(manager.removeRelationship(alter4, alter2));
		assertTrue(manager.removeRelationship(alter1, alter4));

		assertNull(manager.getRelationship(alter4, alter1));
		assertNull(manager.getRelationship(alter4, alter1));
		
		Iterator<Graph.Edge<Relationship>> iter = manager.getRelationships(alter1).iterator();
		assertTrue(iter.hasNext());
		
		assertEquals("protector/partner/caregiver", iter.next().getElement().getType());
		assertTrue(iter.hasNext());
		
		assertEquals("partner", iter.next().getElement().getType());
		assertFalse(iter.hasNext());
	}
}
