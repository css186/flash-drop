package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.utils.Snowflake;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

public class SnowflakeTest {

    public static void main(String[] args) throws InterruptedException {
        Snowflake snowFlake = new Snowflake(2, 1);

        int threadCount = 16;
        int perThread = 100_000;
        long[][] results = new long[threadCount][perThread];

        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int idx = t;
            new Thread(() -> {
                try {
                    readyLatch.countDown();
                    startLatch.await();

                    for (int i = 0; i < perThread; i++) {
                        results[idx][i] = snowFlake.nextId();
                    }
                } catch (Exception e) {
                    System.err.println("Thread " + idx + " error：" + e.getMessage());
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        readyLatch.await();
        startLatch.countDown();
        doneLatch.await();

        // Duplicate check（exclude default 0）
        Set<Long> uniqueIds = new HashSet<>();
        int totalGenerated = 0;
        int duplicateCount = 0;

        for (int t = 0; t < threadCount; t++) {
            for (int i = 0; i < perThread; i++) {
                long id = results[t][i];
                if (id == 0L) continue;
                totalGenerated++;
                if (!uniqueIds.add(id)) {
                    duplicateCount++;
                    if (duplicateCount <= 5) {
                        System.out.println("Duplicated ID：" + id);
                    }
                }
            }
        }

        System.out.println("Total: " + totalGenerated);
        System.out.println("Non-duplicated： " + uniqueIds.size());
        System.out.println("Duplicated: " + duplicateCount);
    }
}
