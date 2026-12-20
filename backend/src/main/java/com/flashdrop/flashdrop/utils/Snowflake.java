package com.flashdrop.flashdrop.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * ID generation algorithm for distributed systems (Snowflake)
 */
@Component
public class Snowflake {

    /*
     * Starting timestamp
     */
    private final static long START_TIMESTAMP = Instant.parse("2026-01-01T00:00:00Z").toEpochMilli();

    /*
     * Bits length for each section
     */
    private final static long SEQUENCE_BIT = 12;
    private final static long MACHINE_BIT = 5;
    private final static long DATACENTER_BIT = 5;

    /*
     * Max value of each section
     */
    private final static long MAX_SEQUENCE_NUM = ~(-1L << SEQUENCE_BIT);
    private final static long MAX_MACHINE_NUM =  ~(-1L << MACHINE_BIT);
    private final static long MAX_DATACENTER_NUM = ~(-1L << DATACENTER_BIT);

    /*
     * Left shift amount for each section
     */
    private final static long MACHINE_LEFT = SEQUENCE_BIT;
    private final static long DATACENTER_LEFT = MACHINE_LEFT + MACHINE_BIT;
    private final static long TIMESTAMP_LEFT = DATACENTER_LEFT + DATACENTER_BIT;


    private long datacenterId;
    private long machineId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    public Snowflake(
            @Value("${snowflake.datacenter-id:0}") long datacenterId,
            @Value("${snowflake.machine-id:0}") long machineId
    ) {
        if (datacenterId > MAX_DATACENTER_NUM || datacenterId < 0) {
            throw new IllegalArgumentException("datacenterId " +
                    "cannot be greater than MAX_DATACENTER_NUM or less than 0");
        }

        if (machineId > MAX_MACHINE_NUM || machineId < 0) {
            throw new IllegalArgumentException("machineId " +
                    "cannot be greater than MAX_MACHINE_NUM or less than 0");
        }
        this.datacenterId = datacenterId;
        this.machineId = machineId;
    }

    /**
     * Get system's current time in milliseconds
     * @return system's current time in milliseconds
     */
    private long getCurrTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Get next milliseconds using busy-waiting
     * @return next milliseconds
     */
    private long getNextMillis() {
        long millis = getCurrTimestamp();
        while (millis <= lastTimestamp) {
            millis = getCurrTimestamp();
        }
        return millis;
    }

    /**
     * Generate next ID
     * @return next ID number
     */
    public synchronized long nextId() {
        long currTimestamp = getCurrTimestamp();
        if (currTimestamp < lastTimestamp) {
            throw new RuntimeException(
                    "Clock moved backwards. Refuse to generate id"
            );
        }

        if (currTimestamp == lastTimestamp) {
            // Same milliseconds -> increment the sequence (in order to be unique)
            // If sequence reaches max value, then reset to 0, and get next millis
            sequence = (sequence + 1) & MAX_SEQUENCE_NUM;
            if (sequence == 0L) {
                currTimestamp = getNextMillis();
            }
        }
        // Different milliseconds -> reset to 0 to start a new sequence
        else {
            sequence = 0L;
        }
        // Update the last timestamp
        lastTimestamp = currTimestamp;

        // Build the ID
        return (currTimestamp - START_TIMESTAMP) << TIMESTAMP_LEFT
                | datacenterId << DATACENTER_LEFT
                | machineId << MACHINE_LEFT
                | sequence;
    }

    public static void main(String[] args) {
        Snowflake snowFlake = new Snowflake(2, 1);
        long start = System.currentTimeMillis();
        for (int i = 0; i < 1_000_000; i++) {
            System.out.println(snowFlake.nextId());
        }
        System.out.println("Time used: " + (System.currentTimeMillis() - start));
    }

}
