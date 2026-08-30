package com.business.broker.controller;

import com.business.broker.dto.TradeRequest;
import com.business.broker.dto.TradeResponse;
import com.business.broker.service.BrokerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class BrokerController {

    private final BrokerService brokerService;

    @PostMapping("/buy")
    public TradeResponse buy(@RequestBody TradeRequest request) {
        return brokerService.buy(request);
    }

    @PostMapping("/sell")
    public TradeResponse sell(@RequestBody TradeRequest request) {
        return brokerService.sell(request);
    }
}
