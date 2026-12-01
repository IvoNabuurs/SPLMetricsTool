package com.analyzer;

import java.io.IOException;
import java.util.Optional;

import com.github.javaparser.JavaParser;
import com.github.javaparser.JavaToken;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.CompilationUnit;

public class JavaFileCleaner {

    // This function parses the given source code as string as Java code
    public static ParseResult<CompilationUnit> parseJavaSource(String source) throws IOException {
        ParserConfiguration configuration = new ParserConfiguration();
        JavaParser parser = new JavaParser(configuration);
        return parser.parse(source);
    }

    // This function cleans a parsed .java file from comments using the parser
    public static String cleanParsedJavaFile(ParseResult<CompilationUnit> result) throws IOException {
        CompilationUnit cu = result.getResult().get();
        StringBuilder noCommentSource = new StringBuilder();

        // Removing comment tokens
        Optional<TokenRange> potTokens = cu.getTokenRange();
        if(potTokens.isPresent()) {
            TokenRange tokens = potTokens.get();
            for(JavaToken token : tokens)
                if (!token.getCategory().isComment())
                    noCommentSource.append(token.getText());
        }

        return noCommentSource.toString();
    }

}
