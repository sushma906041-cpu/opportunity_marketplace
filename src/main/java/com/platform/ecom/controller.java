package main.java.com.platform.ecom;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class controller {

    @GetMapping("/")
    public String getRequest(){

        return "Application is ready";
    }
}
