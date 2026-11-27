package com.xx.UI.complex.textArea.view.dataFormat.example.java;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.Token;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.JavaImp.BlockEnumJava;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.lexer.Java20Lexer;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.parser.Java20ErrorListener;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.parser.Java20Parser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BDAnalyseJava extends BDAnalyse<BlockEnumJava> {
    /**
     * 超大文件只做词法高亮，跳过 Java 语法树解析，避免编辑时长时间占用后台线程。
     */
    private static final int MAX_PARSE_LENGTH = 250_000;

    public BDAnalyseJava() {
        super();
    }

    @Override
    public List<BDToken<BlockEnumJava>> getBDToken(String text) {
        CharStream input = CharStreams.fromString(text);
        Java20Lexer lexer = new Java20Lexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();

        // 词法 token 已覆盖关键字/字符串/注释/操作符；保留全部 token，
        // 让 Identifier/AT 也能得到基础样式（原先用魔法数字 123/86 过滤，语义分支不可达）。
        List<Token<BlockEnumJava>> tokenList = tokens
                .getTokens()
                .stream()
                .filter(token -> token.getType() != org.antlr.v4.runtime.Token.EOF
                        && token.getType() != Java20Lexer.WS)
                .map(token -> Token.transform(token, safeType(token.getType()), token.getText()))
                .toList();

        ArrayList<Token<BlockEnumJava>> rootTokens = new ArrayList<>(tokenList);
        if (text.length() <= MAX_PARSE_LENGTH) {
            Java20Parser parser = new Java20Parser(tokens);
            parser.removeErrorListeners();
            ArrayList<Token<BlockEnumJava>> errorTokens = new ArrayList<>();
            parser.addErrorListener(new Java20ErrorListener(errorTokens));
            ParseTreeWalker walker = new ParseTreeWalker();
            ArrayList<Token<BlockEnumJava>> semanticTokens = new ArrayList<>();
            BDJavaListener listener = new BDJavaListener(semanticTokens);
            walker.walk(listener, parser.start_());
            // 只追加语义 token（方法名/字段名/注解/错误），避免与词法 token 完全重复
            for (Token<BlockEnumJava> token : semanticTokens) {
                BlockEnumJava type = token.type();
                if (type == BlockEnumJava.METHOD_NAME
                        || type == BlockEnumJava.FIELD_NAME
                        || type == BlockEnumJava.AT
                        || type == BlockEnumJava.ERROR) {
                    rootTokens.add(token);
                }
            }
            rootTokens.addAll(errorTokens);
        }

        Map<Integer, BDToken<BlockEnumJava>> map = new HashMap<>();
        rootTokens.forEach(token -> {
            if (token.type().getValue() == org.antlr.v4.runtime.Token.EOF) return;
            String tokenText = token.text();
            String[] split = tokenText.split("\n");
            for (int i = 0; i < split.length; i++) {
                int paraIndex = token.line() + i;
                map.computeIfAbsent(paraIndex, _ -> new BDToken<>(paraIndex)).addRange(token.type(),
                        i == 0 ? token.charPositionInLine() : 0,
                        (i == 0 ? token.charPositionInLine() : 0) + split[i].length(),
                        token.info());
            }
        });
        return map
                .values()
                .stream()
                .toList();
    }

    private static BlockEnumJava safeType(int tokenType) {
        try {
            return BlockEnumJava.fromValue(tokenType);
        } catch (IllegalArgumentException e) {
            // 语法文件升级后可能出现枚举未覆盖的新 token 类型，降级为 UNDEFINED，避免整篇高亮失败
            return BlockEnumJava.UNDEFINED;
        }
    }

    @Override
    public BlockEnumJava getUndefinedType() {
        return BlockEnumJava.UNDEFINED.undefinedType();
    }
}
