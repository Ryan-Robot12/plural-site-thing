package managers;

import java.io.*;
import java.util.*;

import core.Alter;
import edu.ncsu.csc316.dsa.graph.AdjacencyMapGraph;
import edu.ncsu.csc316.dsa.graph.Graph;
import data.Relationship;

public class RelationshipManager {
	private Graph<Alter, Relationship> relationships;
	private Map<Alter, Graph.Vertex<Alter>> vertices;

	public RelationshipManager(String filepath) {
		relationships = new AdjacencyMapGraph<Alter, Relationship>();
	}
	
	public void addAlter(Alter alter) {
		vertices.put(alter, relationships.insertVertex(alter));
	}

	public boolean addRelationship(Alter alter1, Alter alter2, String type) {
		Graph.Vertex<Alter> v1 = vertices.get(alter1);
		Graph.Vertex<Alter> v2 = vertices.get(alter2);
		if (v1 == null || v2 == null) {
			return false;
		}
		relationships.insertEdge(v1, v2, new Relationship(type));
		return true;
	}

	public boolean removeRelationship(Alter alter1, Alter alter2, Relationship which) {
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
	
	public Iterable<Graph.Edge<Relationship>> getRelationships(Alter alter) {
		Graph.Vertex<Alter> v1 = vertices.get(alter);
		if (v1 == null) {
			return null;
		}
		return relationships.outgoingEdges(v1);
	}

	public Graph<Alter, Relationship> getAllRelationships() {
		return relationships;
	}

}
