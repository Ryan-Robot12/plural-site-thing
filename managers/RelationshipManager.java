package pluralsite.managers;

import java.io.*;
import java.util.*;

import edu.ncsu.csc316.dsa.graph.AdjacencyMapGraph;
import edu.ncsu.csc316.dsa.graph.Graph;
import pluralsite.data.Alter;
import pluralsite.data.Relationship;

public class RelationshipManager {
	private Graph<Alter, Relationship> relationships;
	private Map<Alter, Graph.Vertex<Alter>> vertices;

	public RelationshipManager(String filepath) {
		relationships = new AdjacencyMapGraph<Alter, Relationship>();
	}
	
	public void addAlter(Alter alter) {
		vertices.put(alter, relationships.insertVertex(alter));
	}

	public void addRelationship(Alter alter1, Alter alter2, String type) {
		relationships.insertEdge(vertices.get(alter1), vertices.get(alter2), new Relationship(type));
	}

	public void removeRelationship(Alter alter1, Alter alter2, Relationship which) {
		Graph.Edge<Relationship> edge = relationships.getEdge(vertices.get(alter1), vertices.get(alter2));
		if (edge == null) {
			return;
		}
		relationships.removeEdge(edge);
	}
	
	public Iterable<Graph.Edge<Relationship>> getRelationships(Alter alter) {
		return relationships.outgoingEdges(vertices.get(alter));
	}

	public Graph<Alter, Relationship> getAllRelationships() {
		return relationships;
	}

}
