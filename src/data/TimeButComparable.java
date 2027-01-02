//package data;
//
//import java.time.LocalDateTime;
//
//// i hate you. why
//public class TimeButComparable implements Comparable<TimeButComparable> {
//	private LocalDateTime timestamp;
//	
//	public TimeButComparable(LocalDateTime timestamp) {
//		this.timestamp = timestamp;
//	}
//	
//	public LocalDateTime getTimestamp() {
//		return this.timestamp;
//	}
//	
//	@Override
//	public int compareTo(TimeButComparable other) {
//		return this.getTimestamp().compareTo(other.getTimestamp());
//	}
//	
//	@Override
//	public boolean equals(Object other) {
//		if (!(other instanceof TimeButComparable)) {
//			return false;
//		}
//		return ((TimeButComparable)other).getTimestamp().equals(this.getTimestamp());
//	}
//}
