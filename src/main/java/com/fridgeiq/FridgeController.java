
package com.fridgeiq;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FridgeController {

    @GetMapping("/api/welcome")
    public String welcome() {
        return "Welcome to FridgeIQ!";
    }
}

