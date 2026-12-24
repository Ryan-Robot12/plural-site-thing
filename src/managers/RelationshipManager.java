package managers;

import java.util.*;

import core.Alter;
import edu.ncsu.csc316.dsa.graph.AdjacencyMapGraph;
import edu.ncsu.csc316.dsa.graph.Graph;
import data.Relationship;

/**
 * Helper class to manage relationships between alters
 */
public class RelationshipManager {
	/**
	 * Graph of relationships between different alters
	 */
	private Graph<Alter, Relationship> relationships;
	/**
	 * Map of alter:graph vertex
	 */
	private Map<Alter, Graph.Vertex<Alter>> vertices;

	/**
	 * Creates a new empty relationship manager
	 */
	public RelationshipManager() {
		this(new AdjacencyMapGraph<Alter, Relationship>());
	}
	
	/**
	 * Creates a new relationship manager with the given initial relationships
	 * @param relationships the initial relationships
	 */
	public RelationshipManager(Graph<Alter, Relationship> relationships) {
		this.relationships = relationships;
		for (Graph.Vertex<Alter> v : relationships.vertices()) {
			vertices.put(v.getElement(), v);
		}
	}
	
	/**
	 * Adds a given alter into the graph. Shouldn't allow duplicates due to internal map
	 * @param alter the alter to add
	 */
	public void addAlter(Alter alter) {
		if (vertices.get(alter) != null) {
			return;
		}
		vertices.put(alter, relationships.insertVertex(alter));
	}

	/**
	 * Adds a given relationship between two alters
	 * @param alter1 alter 1
	 * @param alter2 alter 2
	 * @param type the type of the relationship
	 * @return false if alter1 or alter2 is not in the graph, true if inserting the edge was successful
	 */
	public boolean addRelationship(Alter alter1, Alter alter2, String type) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return false;
		}
		relationships.insertEdge(v1, v2, new Relationship(type));
		return true;
	}

	/**
	 * Removes a relationship between two alters
	 * @param alter1 alter 1
	 * @param alter2 alter 2
	 * @return false if either alter is not in the graph, or if the relationship does not exist. true if successful
	 */
	public boolean removeRelationship(Alter alter1, Alter alter2) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return false;
		}
		Graph.Edge<Relationship> edge = relationships.getEdge(v1, v2);
		if (edge == null) {
			return false;
		}
		relationships.removeEdge(edge);
		return true;
	}
	
	/**
	 * Gets the list of relationships of a given alter
	 * @param alter the alter to get relationships for
	 * @return null if the alter is not in the relationship graph, otherwise an Iterable
	 */
	public Iterable<Graph.Edge<Relationship>> getRelationships(Alter alter) {
		Graph.Vertex<Alter> v1 = vertices.get(alter);
		if (v1 == null) {
			return null;
		}
		return relationships.outgoingEdges(v1);
	}

	/**
	 * Gets and returns all relationships in the graph
	 * @return all known relationships
	 */
	public Graph<Alter, Relationship> getAllRelationships() {
		return relationships;
	}

}
