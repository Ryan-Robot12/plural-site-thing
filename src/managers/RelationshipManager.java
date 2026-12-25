package managers;

import java.util.*;

import core.Alter;
import data.Relationship;
import edu.ncsu.csc316.dsa.graph.AdjacencyMapGraph;
import edu.ncsu.csc316.dsa.graph.Graph;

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
		this(new AdjacencyMapGraph<Alter, Relationship>(true));
	}
	
	/**
	 * Creates a new relationship manager with the given initial relationships
	 * @param relationships the initial relationships
	 */
	public RelationshipManager(Graph<Alter, Relationship> relationships) {
		if (!relationships.isDirected()) {
			throw new IllegalArgumentException("Make sure the graph is directed!");
		}
		this.relationships = relationships;
		this.vertices = new HashMap<Alter, Graph.Vertex<Alter>>();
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
	 */
	public void addRelationship(Alter alter1, Alter alter2, String type) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null) {
			addAlter(alter1);
			v1 = vertices.get(alter1);
		}
		if (v2 == null) {
			addAlter(alter2);
			v2 = vertices.get(alter2);
		}
		relationships.insertEdge(v1, v2, new Relationship(alter1, alter2, type));
	}

	/**
	 * Removes a relationship between two alters
	 * @param alter1 alter 1
	 * @param alter2 alter 2
	 * @return false if the relationship does not exist. true if successful
	 */
	public boolean removeRelationship(Alter alter1, Alter alter2) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null) {
			addAlter(alter1);
			v1 = vertices.get(alter1);
		}
		if (v2 == null) {
			addAlter(alter2);
			v2 = vertices.get(alter2);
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
	 * @return Iterable[Graph.Edge[Relationship]]
	 */
	public Iterable<Graph.Edge<Relationship>> getRelationships(Alter alter) {
		Graph.Vertex<Alter> v1 = vertices.get(alter);
		if (v1 == null) {
			addAlter(alter);
			v1 = vertices.get(alter);
		}
		return relationships.outgoingEdges(v1);
	}
	
	public String getRelationship(Alter alter1, Alter alter2) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null) {
			addAlter(alter1);
			v1 = vertices.get(alter1);
		}
		if (v2 == null) {
			addAlter(alter2);
			v2 = vertices.get(alter2);
		}
		Graph.Edge<Relationship> relationship = relationships.getEdge(v1, v2);
		return relationship == null ? null : relationship.getElement().getType();
	}

	/**
	 * Gets and returns all relationships in the graph
	 * @return all known relationships
	 */
	public Graph<Alter, Relationship> getAllRelationships() {
		return relationships;
	}
	
	public Iterable<Graph.Vertex<Alter>> getAltersInGraph() {
		return relationships.vertices();
	}
	
	public Iterable<Graph.Edge<Relationship>> getRelationships() {
		return relationships.edges();
	}
}
