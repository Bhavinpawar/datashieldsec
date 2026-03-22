////package com.datashieldsec.datashieldsec.controller;
////
////import org.springframework.stereotype.Controller;
////import org.springframework.web.bind.annotation.GetMapping;
////
////
////
////@Controller
////public class HomeController {
////
////    @GetMapping("/")
////    public String home() {
////        return "index";
////    }
////
////    @GetMapping("/services")
////    public String services() {
////        return "services";
////    }
////
////}
//
////package com.datashieldsec.datashieldsec.controller.controller;
//package com.datashieldsec.datashieldsec.controller;
//
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@Controller
//public class HomeController {
//
//    // Home Page
//    @GetMapping("/")
//    public String home() {
//        return "index";
//    }
//
//    // Services Page
//    @GetMapping("/services")
//    public String services() {
//        return "services";
//    }
//
//    // Contact Page (OPEN FORM)
//    @GetMapping("/contact")
//    public String contactPage() {
//        return "contact";
//    }
//
//    // Contact Form Submit (HANDLE DATA)
//    @PostMapping("/contact")
//    public String handleContact(
//            @RequestParam String name,
//            @RequestParam String email,
//            @RequestParam String message
//    ) {
//        System.out.println("New Lead:");
//        System.out.println("Name: " + name);
//        System.out.println("Email: " + email);
//        System.out.println("Message: " + message);
//
//        return "contact";
//    }
//}
