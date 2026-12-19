package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.utils.JedisService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JedisServiceTest {


    @Resource
    private JedisService jedisService;

    @Test
    public void setTest() {
        jedisService.setValue("age", 100L);
    }

    @Test
    public void getTest() {
        String age = jedisService.getValue("age");
        assertEquals("100", age);
    }

    @Test
    public void normalStockTest() {
        jedisService.setValue("stock:12", 10L);
        String stock = jedisService.getValue("stock:12");
        assertEquals("10", stock);
        boolean result = jedisService.stockDeductionValidator("stock:12");
        assertTrue(result);

        stock = jedisService.getValue("stock:12");
        assertEquals("9", stock);
    }

    @Test
    public void notEnoughStockTest() {
        jedisService.setValue("stock:12", 0L);
        String stock = jedisService.getValue("stock:12");
        assertEquals("0", stock);
        boolean result = jedisService.stockDeductionValidator("stock:12");
        assertFalse(result);

        stock = jedisService.getValue("stock:12");
        assertEquals("0", stock);
    }

}
