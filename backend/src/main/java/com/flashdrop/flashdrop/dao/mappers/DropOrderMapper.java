package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropOrder;

public interface DropOrderMapper {

    void insertOrder(DropOrder order);

    DropOrder getOrderByOrderNo(String orderNo);

    void updateOrder(DropOrder order);

    Integer closeOrderIfPending(String orderNo);

}

