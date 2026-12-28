package util;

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

public class ThreadedSearchingTest {
	static class Searcher {
		private int numThreadsWorking;
		private final Lock numDoneLock = new ReentrantLock();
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
		
		public List<FrontEntry> searchByType(List<FrontEntry> alterEntries, FrontStatus type) {
			List<FrontEntry> matches = new ArrayList<FrontEntry>();

			if (alterEntries == null) {
				return matches;
			}
			
			int numThreads = Math.min(alterEntries.size() / 80, 4);
			this.setNumThreadsWorking(numThreads);

			List<List<FrontEntry>> chunks = partitionEvenly(alterEntries, numThreads);
			List<Runnable> runnables = new ArrayList<Runnable>();
	        List<FrontEntry> results = Collections.synchronizedList(new ArrayList<FrontEntry>());
	        
	        for (int i = 0; i < numThreads; i++) {
	        	List<FrontEntry> toProcess = chunks.get(i);
	        	int chunk = i;
				runnables.addLast(() -> this.searchByTypeHelper(toProcess, type, results, chunk));
			}
			
	        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
	        for (int i = 0; i < numThreads; i++) {
	        	executor.submit(runnables.get(i));
	        }
	        
	        return results;
		}
		
		private void searchByTypeHelper(List<FrontEntry> listToCheck, FrontStatus type, List<FrontEntry> toAddTo, int threadNum) {
			for (FrontEntry check : listToCheck) {
//				System.out.println("thread " + threadNum + " is processing..");
//				System.out.println("checking: " + check);
				if (check.type.equals(type)) {
					toAddTo.addLast(check);
				}
				try {
					Thread.sleep(500);
				} catch (InterruptedException e) {}
			}
			this.decrementThreadsWorking();
		}
	}
	
	public static void main(String[] args) {
		List<FrontEntry> entries = new ArrayList<FrontEntry>();
		Alter alter = new Alter("abc", "def");
		
		for (int i = 0; i < 20; i++) {
			entries.addLast(new FrontEntry(alter, FrontStatus.FRONTING, String.valueOf(i)));

			entries.addLast(new FrontEntry(alter, FrontStatus.COCON, String.valueOf(i)));
			
			entries.addLast(new FrontEntry(alter, FrontStatus.COFRONTING, String.valueOf(i)));
		}
		
		Searcher searcher = new Searcher();
		
		List<FrontEntry> parsed = searcher.searchByType(entries, FrontStatus.COCON);
		int currentIndex = 0;
		while (searcher.isProcessing()) {
			for (int i = currentIndex; i < parsed.size(); i++) {
				System.out.println("found: " + parsed.get(i));
				currentIndex++;
			}
		}
		System.out.println("done");
	}
}
