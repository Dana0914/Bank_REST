package com.example.bankcards.util;


import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

public class PageableUtils {

    private PageableUtils() {}

    public static List<Sort.Order> parseSort(String[] sort) {
        List<Sort.Order> orders = new ArrayList<>();
        for (String s : sort) {
            String[] parts = s.split(",");
            if (parts.length == 2) {
                orders.add(new Sort.Order(
                        Sort.Direction.fromString(parts[1]),
                        parts[0]
                ));
            } else {
                orders.add(new Sort.Order(Sort.Direction.ASC, parts[0]));
            }
        }
        return orders;
    }
}

