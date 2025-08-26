package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class Ordertask {
    @Autowired
    private OrderMapper orderMapper;
 @Scheduled(cron = "0 1 0 * * ?")
    public void processTimeoutOrder(){
     log.info("处理支付超时订单{}", LocalDateTime.now());
     List<Orders> byStatusAndOrderTimeLT = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, LocalDateTime.now().plusMinutes(-15));
     if (byStatusAndOrderTimeLT!= null&& byStatusAndOrderTimeLT.size()>0){
         for (Orders order : byStatusAndOrderTimeLT) {
             order.setStatus(Orders.CANCELLED);
             order.setCancelReason("支付超时");
             order.setCancelTime(LocalDateTime.now());
             orderMapper.update(order);
         }
     }
 }
 @Scheduled(cron = "0 0 1 * * ?")
 public void processDeliveryOrder(){
     log.info("处理处于待派送状态的订单{}", LocalDateTime.now());
     List<Orders> byStatusAndOrderTimeLT = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, LocalDateTime.now().plusMinutes(-60));
     if (byStatusAndOrderTimeLT!= null&& byStatusAndOrderTimeLT.size()>0){
         for (Orders order : byStatusAndOrderTimeLT) {
             order.setStatus(Orders.COMPLETED);
             order.setCancelReason("支付超时");
             order.setCancelTime(LocalDateTime.now());
             orderMapper.update(order);
         }
     }
 }
}
