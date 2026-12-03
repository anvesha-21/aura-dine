package com.auradine.service;

import com.auradine.model.MenuItem;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** 100% pure-vegetarian digital menu. */
@Service
public class MenuService {

    private final List<MenuItem> items = Collections.unmodifiableList(Arrays.asList(
            new MenuItem(1, "Paneer Tikka Masala", "Mains", 420,
                    "Charcoal-kissed cottage cheese in a smoky tomato-cashew gravy.", "img/dishes/paneer-tikka.jpg"),
            new MenuItem(2, "Dal Makhani", "Mains", 340,
                    "Black lentils slow-simmered overnight with butter and cream.", "img/dishes/dal-makhani.jpg"),
            new MenuItem(3, "Truffle Mushroom Risotto", "Mains", 690,
                    "Arborio rice, wild mushrooms, parmesan and black truffle oil.", "img/dishes/risotto.jpg"),
            new MenuItem(4, "Veg Biryani", "Mains", 360,
                    "Long-grain basmati layered with seasonal vegetables and saffron.", "img/dishes/biryani.jpg"),
            new MenuItem(5, "Hara Bhara Kebab", "Starters", 310,
                    "Spinach and green pea patties with mint chutney.", "img/dishes/kebab.jpg"),
            new MenuItem(6, "Malai Broccoli", "Starters", 380,
                    "Broccoli florets marinated in cashew cream and white pepper.", "img/dishes/broccoli.jpg"),
            new MenuItem(7, "Garlic Naan", "Breads", 90,
                    "Tandoor-baked leavened bread brushed with roasted garlic butter.", "img/dishes/naan.jpg"),
            new MenuItem(8, "Saffron Kulfi", "Desserts", 250,
                    "Slow-churned pistachio and saffron kulfi.", "img/dishes/kulfi.jpg")
    ));

    public List<MenuItem> getAll() {
        return items;
    }

    public Optional<MenuItem> findById(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst();
    }

    public List<String> getCategories() {
        return items.stream().map(MenuItem::getCategory).distinct().collect(Collectors.toList());
    }
}
