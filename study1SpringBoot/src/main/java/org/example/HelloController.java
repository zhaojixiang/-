package org.example;

import org.springframework.web.bind.annotation.*;

@RestController
public class HelloController {

    private final GreetingServiceInterface helloService;

    public HelloController(GreetingServiceInterface helloService) {
        this.helloService = helloService;
    }

    @GetMapping("/hello")
    public HelloResponse hello(@RequestParam(name = "user", required = true) String userName) {
//         return "Hello " + userName + ", Spring Boot!";
//        return new HelloResponse(
//                userName,
//                "hello"
//        );
        return helloService.greet(userName, null);
    }

    @PostMapping("/hello")
    public HelloResponse hello1(@RequestBody HelloRequest request) {
//        return new HelloResponse(
//                request.user(),
//                request.greeting()
//        );
        return helloService.greet(request.user(), request.greeting());
    }

}
