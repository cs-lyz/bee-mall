package com.cs.controller.user;

import com.cs.common.Result;
import com.cs.service.OrderService;
import com.cs.vo.OrderItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/user/order")
public class OrderController {


    @Autowired
    private OrderService orderService;
//    查询订单详情，根据订单号

//    查询用户订单

//    创建订单 优惠券呢  我觉得要传回来couponId,可能有很多券  然后要传回来商品Id吧，可能也是复数
    @RequestMapping("/create")
    public Result<String> createOrder(HttpSession session, List<OrderItemVO> orderItemsVO) {
        Long  userId = (Long)session.getAttribute("userId");
        return orderService.createOrder(userId,orderItemsVO);
    }
//   TODO 创建秒杀订单

//    支付订单
    @RequestMapping("/pay")
    public Result<String> payOrder(HttpSession session,@RequestParam("orderNo") String orderNo,
                                   @RequestParam("payType") int payType){
        Long  userId = (Long)session.getAttribute("userId");
        return orderService.payOrder(payType,userId,orderNo);
    }

}
