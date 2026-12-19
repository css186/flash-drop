package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.utils.RedisService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RedisServiceTest {

    @Resource
    private RedisService redisService;

    @Test
    public void normalStockTest() {
        redisService.setValue("stock:12", 10L);
        String stock = redisService.getValue("stock:12");
        assertEquals("10", stock);
        boolean result = redisService.stockDeductionValidator("stock:12");
        assertTrue(result);

        stock = redisService.getValue("stock:12");
        assertEquals("9", stock);
    }

    @Test
    public void notEnoughStockTest() {
        redisService.setValue("stock:12", 0L);
        String stock = redisService.getValue("stock:12");
        assertEquals("0", stock);
        boolean result = redisService.stockDeductionValidator("stock:12");
        assertFalse(result);

        stock = redisService.getValue("stock:12");
        assertEquals("0", stock);
    }
}
