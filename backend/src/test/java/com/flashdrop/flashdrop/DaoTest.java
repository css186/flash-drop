package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@SpringBootTest
public class DaoTest {

    @Resource
    private DropEventMapper dropEventMapper;

    @Test
    @Transactional
    void DropEventTest() {
        DropEvent dropEvent = new DropEvent();
        dropEvent.setName("Test");
        dropEvent.setCommodityId(999L);
        dropEvent.setTotalStock(999);
        dropEvent.setDropPrice(new BigDecimal(99));
        dropEvent.setStatus(0);
        dropEvent.setOriginalPrice(new BigDecimal(99));
        dropEvent.setAvailableStock(100);
        dropEvent.setLockedStock(0);
        Instant now = Instant.now();
        dropEvent.setStartTime(now);
        dropEvent.setEndTime(now.plus(Duration.ofHours(1)));
        dropEventMapper.insertSelective(dropEvent);
        System.out.println("===>>>" + dropEventMapper.selectEventById(dropEvent.getId()));
    }
}
