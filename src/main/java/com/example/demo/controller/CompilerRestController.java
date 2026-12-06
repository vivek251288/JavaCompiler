package com.example.demo.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.CompileRequest;
import com.example.demo.dto.CompileResponse;
import com.example.demo.service.CompilerService;

@RestController
@RequestMapping("/api/compiler")
public class CompilerRestController {

    private final CompilerService compilerService;

    public CompilerRestController(
            CompilerService compilerService) {
        this.compilerService = compilerService;
    }

    @PostMapping("/run")
    public ResponseEntity<CompileResponse> runCode(
            @RequestBody CompileRequest request) {

        CompileResponse response = compilerService.execute(request);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(response);
    }
}