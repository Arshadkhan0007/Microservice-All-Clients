package com.example.OrderServiceFeignClient.service;

import com.example.OrderServiceFeignClient.client.InventoryService.InventoryServiceClient;
import com.example.OrderServiceFeignClient.client.InventoryService.ProductDto;
import com.example.OrderServiceFeignClient.dto.OrderItemDto;
import com.example.OrderServiceFeignClient.dto.OrderRequestDto;
import com.example.OrderServiceFeignClient.dto.OrderResponseDto;
import com.example.OrderServiceFeignClient.entity.Order;
import com.example.OrderServiceFeignClient.entity.OrderItem;
import com.example.OrderServiceFeignClient.exception.ResourceNotFoundException;
import com.example.OrderServiceFeignClient.repository.OrderRepository;
import com.example.OrderServiceFeignClient.security.JwtUtil;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryServiceClient inventoryServiceClient;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    public OrderService(OrderRepository orderRepository, InventoryServiceClient inventoryServiceClient, JwtUtil jwtUtil, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.inventoryServiceClient = inventoryServiceClient;
        this.jwtUtil = jwtUtil;
        this.modelMapper = modelMapper;
    }

    @Transactional
    public OrderResponseDto createOrder(List<OrderRequestDto> requestDtoList) {

        List<ProductDto> products = inventoryServiceClient.getAllProductsById(requestDtoList.stream()
                .map(OrderRequestDto::getProductId)
                .toList()).getBody();

        if(products.get(0).getProductId() == 0) return new OrderResponseDto();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String username = jwtUtil.extractUsername(attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION).substring(7));

        Map<Integer, Integer> quantityMap =
                requestDtoList.stream()
                        .collect(Collectors.toMap(
                                OrderRequestDto::getProductId,
                                OrderRequestDto::getProductQuantity));

        int totalNoOfItems = 0;
        List<OrderItem> orderItemList = new ArrayList<>();
        double totalPrice = 0.0;
        for(ProductDto productDto : products) {
            Integer quantity = quantityMap.getOrDefault(productDto.getProductId(), 0);
            totalNoOfItems += quantity;
            totalPrice += productDto.getProductPrice() * quantity;
            orderItemList.add(new OrderItem(null, productDto.getProductId(), productDto.getProductName(), productDto.getProductPrice(), quantity, null));
        }

        inventoryServiceClient.updateInventory(quantityMap);

        OrderResponseDto orderResponseDto = modelMapper.map(orderRepository.save(new Order(null, username, totalNoOfItems, orderItemList, totalPrice)), OrderResponseDto.class);
        orderResponseDto.setItems(modelMapper.map(orderItemList, new TypeToken<List<OrderItemDto>>() {}.getType()));

        return orderResponseDto;
    }

    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> {
                    OrderResponseDto orderResponseDto = modelMapper.map(order, OrderResponseDto.class);
                    orderResponseDto.setItems(order.getItems().stream()
                            .map(orderItem -> modelMapper.map(orderItem, OrderItemDto.class))
                            .toList());
                    return orderResponseDto;
                })
                .toList();
    }

    public OrderResponseDto getOrderById(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order with ID: " + orderId + " does not exist"));
        OrderResponseDto orderResponseDto = modelMapper.map(order, OrderResponseDto.class);
        orderResponseDto.setItems(
                order.getItems().stream()
                        .map(orderItem -> modelMapper.map(orderItem, OrderItemDto.class))
                        .toList()
        );
        return orderResponseDto;

    }

    public List<OrderResponseDto> getOrderByUsername() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String username = jwtUtil.extractUsername(attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION).substring(7));

        return orderRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("username: " + username + " does not exist!")).stream()
                .map(order -> {
                    OrderResponseDto orderResponseDto = modelMapper.map(order, OrderResponseDto.class);
                    orderResponseDto.setItems(order.getItems().stream()
                            .map(orderItem -> modelMapper.map(orderItem, OrderItemDto.class))
                            .toList());
                    return orderResponseDto;
                })
                .toList();
    }

    public String test(String string) {
        return inventoryServiceClient.test(string).getBody();
    }
}
