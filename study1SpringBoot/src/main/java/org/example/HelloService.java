package org.example;

import org.springframework.stereotype.Service;

@Service
public class HelloService implements GreetingServiceInterface {

    @Override
    public HelloResponse greet(String user, String greeting) {
        if (greeting == null || greeting.isBlank()) {
            greeting = "hello";
        }
        user = user.toUpperCase();
        return new HelloResponse(user, greeting);
    }
}