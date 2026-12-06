package com.example.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.demo.dto.CompileRequest;
import com.example.demo.dto.CompileResponse;
import com.example.demo.executor.CodeExecutor;

@Service
public class CompilerServiceImpl implements CompilerService {

    private final CodeExecutor codeExecutor;

    public CompilerServiceImpl(CodeExecutor codeExecutor) {
        this.codeExecutor = codeExecutor;
    }

    @Override
    public CompileResponse execute(CompileRequest request) {

        if (request == null
                || request.getLanguage() == null
                || request.getCode() == null
                || request.getLanguage().isBlank()
                || request.getCode().isBlank()) {

            return new CompileResponse(
                false, "Language and code are required.", 0);
        }

        if (request.getCode().length() > 100000) {
            return new CompileResponse(
                false, "Code size exceeded.", 0);
        }

        String language = request.getLanguage().toLowerCase();

        if (!List.of("java", "python", "cpp", "javascript")
                .contains(language)) {

            return new CompileResponse(
                false, "Unsupported programming language.", 0);
        }

        String input = request.getInput() == null
                ? "" : request.getInput();

        return codeExecutor.execute(
            language, request.getCode(), input);
    }
}
