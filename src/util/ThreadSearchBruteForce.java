package util;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;

public class ThreadSearchBruteForce {
	static class Searcher {
		private int numThreadsWorking;
		private final Lock numDoneLock = new ReentrantLock();
		private List<FrontEntry> results;
		public Searcher() {}
		
		public boolean isProcessing() {
			numDoneLock.lock();
			boolean isWorking = this.numThreadsWorking > 0;
			numDoneLock.unlock();
			return isWorking;
		}
		
		private void decrementThreadsWorking() {
			numDoneLock.lock();
			this.numThreadsWorking--;
			numDoneLock.unlock();
		}
		
		private void setNumThreadsWorking(int num) {
			numDoneLock.lock();
			this.numThreadsWorking = num;
			numDoneLock.unlock();
		}
		
	    private <T> List<List<T>> partitionEvenly(List<T> list, int maxChunks) {
	        int total = list.size();
	        int numChunks = Math.min(total, maxChunks);
	        int baseSize = total / numChunks;
	        int remainder = total % numChunks;

	        List<List<T>> chunks = new ArrayList<>(numChunks);
	        int start = 0;

	        for (int i = 0; i < numChunks; i++) {
	            int chunkSize = baseSize + (i < remainder ? 1 : 0);
	            int end = start + chunkSize;
	            // Copy into a new ArrayList so downstream mutation won't affect backing list/sublist views
	            chunks.add(new ArrayList<>(list.subList(start, end)));
	            start = end;
	        }

	        return chunks;
	    }
	    
	    private synchronized void addToResults(FrontEntry entry) {
	    	this.results.addLast(entry);
	    }
		
		public List<FrontEntry> searchByType(List<FrontEntry> alterEntries, FrontStatus type, int numThreads) {

			if (alterEntries == null) {
				return new ArrayList<FrontEntry>();
			}
			
//			int numThreads = Math.min(alterEntries.size() / 80, 4);
			this.setNumThreadsWorking(numThreads);

			List<List<FrontEntry>> chunks = partitionEvenly(alterEntries, numThreads);
			List<Runnable> runnables = new ArrayList<Runnable>();
//	        List<FrontEntry> results = Collections.synchronizedList(new ArrayList<FrontEntry>());
			this.results = new ArrayList<FrontEntry>();
	        
	        for (int i = 0; i < numThreads; i++) {
	        	List<FrontEntry> toProcess = chunks.get(i);
	        	int chunk = i;
				runnables.addLast(() -> this.searchByTypeHelper(toProcess, type));
			}
			
	        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
	        for (int i = 0; i < numThreads; i++) {
	        	executor.submit(runnables.get(i));
	        }
	        
	        return results;
		}
		
		public List<FrontEntry> searchByNote(List<FrontEntry> alterEntries, String note, int numThreads) {

			if (alterEntries == null) {
				return new ArrayList<FrontEntry>();
			}
			
//			int numThreads = Math.min(alterEntries.size() / 80, 4);
			this.setNumThreadsWorking(numThreads);

			List<List<FrontEntry>> chunks = partitionEvenly(alterEntries, numThreads);
			List<Runnable> runnables = new ArrayList<Runnable>();
//	        List<FrontEntry> results = Collections.synchronizedList(new ArrayList<FrontEntry>());
			this.results = new ArrayList<FrontEntry>();
	        
	        for (int i = 0; i < numThreads; i++) {
	        	List<FrontEntry> toProcess = chunks.get(i);
	        	int chunk = i;
				runnables.addLast(() -> this.searchByNoteHelper(toProcess, note));
			}
			
	        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
	        for (int i = 0; i < numThreads; i++) {
	        	executor.submit(runnables.get(i));
	        }
	        
	        return results;
		}
		
		private void searchByTypeHelper(List<FrontEntry> listToCheck, FrontStatus type) {
			for (FrontEntry check : listToCheck) {
				if (check.type.equals(type)) {
					this.addToResults(check);
				}
			}
			this.decrementThreadsWorking();
		}
		
		private void searchByNoteHelper(List<FrontEntry> listToCheck, String note) {
			for (FrontEntry check : listToCheck) {
				if (check.note.toLowerCase().contains(note)) {
					this.addToResults(check);
				}
			}
			this.decrementThreadsWorking();
		}
	}
	
	public static void main(String[] args) {
		List<FrontEntry> entries = new ArrayList<FrontEntry>();
		Alter alter = new Alter("abc", "def");
		
		for (int i = 0; i < 5000000; i++) {
			entries.addLast(new FrontEntry(alter, FrontStatus.FRONTING, "FRONT: " + String.valueOf(i)));

			entries.addLast(new FrontEntry(alter, FrontStatus.COCON, "COCON: " + String.valueOf(i)));
			
			entries.addLast(new FrontEntry(alter, FrontStatus.COFRONTING, "COFRONTING: " + String.valueOf(i)));
		}
		
		Searcher searcher = new Searcher();
		
		for (int i = 1; i <= Runtime.getRuntime().availableProcessors(); i++) {
//			System.out.println("searching with " + i + " threads");
			LocalDateTime t1 = LocalDateTime.now();
			List<FrontEntry> parsed = searcher.searchByType(entries, FrontStatus.COCON, i);
//			int currentIndex = 0;
			while (searcher.isProcessing()) {
//				for (int i = currentIndex; i < parsed.size(); i++) {
//					System.out.println("found: " + parsed.get(i));
//					currentIndex++;
//				}
			}
			if (parsed.size() != entries.size() / 3) {
				System.out.println("err :(");
				System.out.println("nthreads = " + i);
			}
			LocalDateTime t2 = LocalDateTime.now();
			System.out.println("finished: " + i + " threads processed " + entries.size() + " entries in " + ChronoUnit.MILLIS.between(t1, t2) + "ms");
			/** 
			 * results:
			 * finished: 1 threads processed 15000000 entries in 219ms
			 * finished: 2 threads processed 15000000 entries in 259ms
			 * finished: 3 threads processed 15000000 entries in 292ms
			 * finished: 4 threads processed 15000000 entries in 281ms
			 * finished: 5 threads processed 15000000 entries in 320ms
			 * finished: 6 threads processed 15000000 entries in 315ms
			 * finished: 7 threads processed 15000000 entries in 717ms
			 * finished: 8 threads processed 15000000 entries in 1096ms
			 * finished: 9 threads processed 15000000 entries in 334ms
			 * finished: 10 threads processed 15000000 entries in 334ms
			 * finished: 11 threads processed 15000000 entries in 328ms
			 * finished: 12 threads processed 15000000 entries in 298ms
			 * 
			 * these results suggest i worried too much about performance here lmao
			 * also suggests that the search itself isnt the main performance killer here
			 * suggests that the synchronized list/etc is the main drag on performance
			 * 1.5m entries/0.2 seconds w/ a single thread
			 * FOR TYPE CHECKING
			 * 
			 * String checking:
			 * finished: 1 threads processed 15000000 entries in 601ms
			 * finished: 2 threads processed 15000000 entries in 411ms
			 * finished: 3 threads processed 15000000 entries in 262ms
			 * finished: 4 threads processed 15000000 entries in 250ms
			 * finished: 5 threads processed 15000000 entries in 278ms
			 * finished: 6 threads processed 15000000 entries in 765ms
			 * finished: 7 threads processed 15000000 entries in 1132ms
			 * finished: 8 threads processed 15000000 entries in 293ms
			 * finished: 9 threads processed 15000000 entries in 294ms
			 * finished: 10 threads processed 15000000 entries in 292ms
			 * finished: 11 threads processed 15000000 entries in 275ms
			 * finished: 12 threads processed 15000000 entries in 283ms
			 * 
			 * suggests 3-4 threads is the way to go
			 * server only has 8 threads though, pc has 12
			 * gonna run with 3 for now
			 * this also assumes perfectly even stuff
			 */
		}
		System.exit(0);
	}
}
