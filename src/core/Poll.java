package core;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class Poll {
	private String title;
	private String description;
	private Set<String> options;
	private LocalDateTime deadline;
	// TODO; structure as option:votes for that option, or alter:vote by that alter
	// alter:vote lets me do add/remove votes easily
	// but takes a little more work for calculating where the poll currently lies
	// i think itll be marginally better to have alter:vote
	private Map<Alter, Vote> votes;
	private int ID;
	private boolean archived;
	private boolean deleted;
	
	public Poll(String title, String description, Set<String> options, LocalDateTime deadline, int ID) {
		this(title, description, options, deadline, new HashMap<Alter, Vote>(), ID, false, false);
	}
	
	public Poll(String title, String description, Set<String> options, LocalDateTime deadline,
					Map<Alter, Vote> votes, int ID, boolean archived, boolean deleted) {
		this.title = title;
		this.description = description;
		this.deadline = deadline;
		this.options = options;
		this.votes = votes;
		this.ID = ID;
		this.archived = archived;
		this.deleted = deleted;
	}
	
	public void addOption(String optionName) {
		this.options.add(optionName);
	}
	
	public boolean removeOption(String optionName) {
		if (!this.options.contains(optionName)) {
			return false;
		}
		for (Entry<Alter, Vote> vote : this.votes.entrySet()) {
			if (vote.getValue().option.equals(optionName)) {
				this.votes.remove(vote.getKey());
			}
		}
		return this.options.remove(optionName);
	}
	
	public void setDeadline(LocalDateTime deadline) {
		this.deadline = deadline;
	}
	
	public int getID() {
		return this.ID;
	}
	
	public Set<String> getOptions() {
		return this.options;
	}
	
	public Map<Alter, Vote> getVotes() {
		return this.votes;
	}
	
	public boolean castVote(Alter voter, String option) {
		return this.castVote(voter, option, 1);
	}
	
	/**
	 * Registers a vote as cast by the given alter
	 * @param voter alter casting this vote
	 * @param option option they are voting for
	 * @param weight weight of this vote
	 * @return True if there was not a previous vote by this alter
	 */
	public boolean castVote(Alter voter, String option, int weight) {
		if (!options.contains(option)) {
			return false;
		}
		return votes.put(voter, new Vote(voter, option, weight)) != null;
	}
	
	private class Vote {
		public Alter voter;
		public String option;
		public int weight;
		
		public Vote(Alter voter, String option, int weight) {
			// TODO: don't think this is necessary to check because outer class can check
//			if (!options.contains(option)) {
//				return;
//			}
			this.voter = voter;
			this.option = option;
			this.weight = weight;
		}
	}
}
