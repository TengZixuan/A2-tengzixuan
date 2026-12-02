package com.scu.park;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs several attractions concurrently and keeps a single park-wide total
 * of visitors served, updated safely by all worker threads.
 * <p>
 * A fixed thread pool hands each attraction's work to a worker thread rather
 * than spawning threads by hand. A {@link CountDownLatch} lets the main thread
 * wait until every attraction has finished. An {@link AtomicInteger} protects
 * the shared total against lost updates from concurrent increments.
 */
public class ConcurrentParkRunner {

    /** Park-wide total of visitors served across all attractions. */
    private final AtomicInteger totalServed = new AtomicInteger(0);

    /**
     * Run the given attractions in parallel, each performing its cycles,
     * then report the combined park-wide total.
     *
     * @param attractions attractions to operate concurrently
     * @param cyclesPerAttraction how many cycles each attraction should run
     * @return final park-wide visitor total
     */
    public int runConcurrently(List<Attraction> attractions, int cyclesPerAttraction) {
        totalServed.set(0);
        int workers = Math.max(1, attractions.size());
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        CountDownLatch latch = new CountDownLatch(attractions.size());

        System.out.println("[Concurrency] Starting " + attractions.size()
                + " attraction(s) on a pooled executor.");

        for (Attraction a : attractions) {
            pool.submit(() -> {
                try {
                    for (int c = 0; c < cyclesPerAttraction; c++) {
                        int before = a.historyCount();
                        a.runCycle();
                        int served = a.historyCount() - before;
                        totalServed.addAndGet(served);
                        System.out.println("[Concurrency] " + a.getName()
                                + " added " + served + " to park total.");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            // Wait until every worker has counted down, with a safety timeout.
            boolean finished = latch.await(10, TimeUnit.SECONDS);
            if (!finished) {
                System.out.println("[Concurrency] Timed out waiting for attractions to finish.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrency] Interrupted while waiting: " + e.getMessage());
        } finally {
            pool.shutdown();
        }

        System.out.println("[Concurrency] All attractions finished. Park-wide total served: "
                + totalServed.get());
        return totalServed.get();
    }

    /** @return current park-wide total (thread-safe read) */
    public int getTotalServed() {
        return totalServed.get();
    }
}
