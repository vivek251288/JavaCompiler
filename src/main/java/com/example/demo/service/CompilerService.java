package com.example.demo.service;

import com.example.demo.dto.CompileRequest;
import com.example.demo.dto.CompileResponse;

public interface CompilerService {

    CompileResponse execute(CompileRequest request);
}