package com.example.usermanagement.controller;
import com.example.usermanagement.dto.*;
import com.example.usermanagement.entity.*;
import com.example.usermanagement.service.*;
import com.example.usermanagement.repository.*;
import com.example.usermanagement.exception.*;
import com.example.usermanagement.config.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public org.springframework.web.servlet.ModelAndView home() {
        return new org.springframework.web.servlet.ModelAndView("forward:/index.html");
    }
}